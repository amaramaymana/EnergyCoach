package com.example.energycoach.planning;

import com.example.energycoach.entities.EnergyLog;
import com.example.energycoach.entities.Schedule;
import com.example.energycoach.entities.Task;
import com.example.energycoach.utils.DateHelper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 * Algorithme de planification à règles. Il ne dépend ni de Room ni d'Android :
 * toutes les données lui sont fournies, ce qui le rend testable seul.
 */
public class SchedulePlanner {

    private static final long MIN_MS = 60_000L;

    /** Candidat : une tâche avec son score. */
    private static class Candidate {
        final Task task;
        final double score;
        final boolean critical;

        Candidate(Task task, double score, boolean critical) {
            this.task = task;
            this.score = score;
            this.critical = critical;
        }
    }

    /** Jour à planifier : aujourd'hui, ou demain s'il est trop tard pour aujourd'hui. */
    public static long chooseDay(long now) {
        long today = DateHelper.startOfDay(now);
        long lastUsefulStart = today
                + (PlanningConfig.WINDOW_END_MIN - PlanningConfig.MIN_REMAINING_MIN) * MIN_MS;
        return now < lastUsefulStart ? today : DateHelper.startOfNextDay(now);
    }

    /**
     * @param tasks          tâches candidates (seules « à faire » et « en cours » sont retenues)
     * @param latestLog      dernière saisie énergétique, ou null
     * @param busySlots      créneaux déjà occupés ce jour-là
     * @param alreadyPlanned identifiants des tâches déjà planifiées (ignorées)
     * @param now            heure actuelle en millisecondes
     * @param dayStart       minuit du jour à planifier (voir chooseDay)
     */
    public PlanningResult plan(List<Task> tasks, EnergyLog latestLog, List<Schedule> busySlots,
                               Set<Long> alreadyPlanned, long now, long dayStart) {
        EnergyState state = EnergyState.from(latestLog, now);
        List<PlannedSlot> placed = new ArrayList<>();
        List<UnplacedTask> unplaced = new ArrayList<>();

        if (tasks == null || tasks.isEmpty()) {
            return new PlanningResult(dayStart, state, placed, unplaced);
        }

        final long windowStart = dayStart + PlanningConfig.WINDOW_START_MIN * MIN_MS;
        final long windowEnd = dayStart + PlanningConfig.WINDOW_END_MIN * MIN_MS;
        final long breakMs = PlanningConfig.BREAK_MIN * MIN_MS;
        final long earliest = alignUp(Math.max(windowStart, now), dayStart);

        // Intervalles occupés, élargis de la pause
        List<long[]> busy = new ArrayList<>();
        if (busySlots != null) {
            for (Schedule slot : busySlots) {
                busy.add(new long[]{slot.getStartTime() - breakMs, slot.getEndTime() + breakMs});
            }
        }

        // 1. Candidats et scores
        List<Candidate> candidates = new ArrayList<>();
        for (Task task : tasks) {
            boolean pending = task.getStatus() == Task.STATUS_TODO
                    || task.getStatus() == Task.STATUS_IN_PROGRESS;
            if (!pending) {
                continue;
            }
            if (alreadyPlanned != null && alreadyPlanned.contains(task.getId())) {
                continue;
            }
            candidates.add(new Candidate(task,
                    TaskScorer.score(task, state, dayStart),
                    TaskScorer.isCritical(task, dayStart)));
        }

        // 2. Ordre de placement : critiques d'abord, puis score, puis échéance
        Collections.sort(candidates, (a, b) -> {
            if (a.critical != b.critical) {
                return a.critical ? -1 : 1;
            }
            int byScore = Double.compare(b.score, a.score);
            if (byScore != 0) {
                return byScore;
            }
            long deadlineA = a.task.getDeadline() == 0 ? Long.MAX_VALUE : a.task.getDeadline();
            long deadlineB = b.task.getDeadline() == 0 ? Long.MAX_VALUE : b.task.getDeadline();
            int byDeadline = Long.compare(deadlineA, deadlineB);
            if (byDeadline != 0) {
                return byDeadline;
            }
            return Long.compare(a.task.getId(), b.task.getId());
        });

        // 3. Placement
        for (Candidate candidate : candidates) {
            Task task = candidate.task;
            long durationMs = Math.max(task.getDuration(), PlanningConfig.MIN_TASK_MIN) * MIN_MS;

            if (durationMs > windowEnd - windowStart) {
                unplaced.add(new UnplacedTask(task, UnplacedTask.Reason.TOO_LONG));
                continue;
            }

            // Énergie trop basse pour une tâche difficile non critique : on la reporte
            if (!candidate.critical && state.hasData()
                    && TaskScorer.requiredEnergy(task.getDifficulty()) - state.getEffective() >= 2.0) {
                unplaced.add(new UnplacedTask(task, UnplacedTask.Reason.LOW_ENERGY));
                continue;
            }

            // Limite de fin : l'échéance, si elle tombe pendant la plage
            long limitEnd = windowEnd;
            boolean limitedByDeadline = false;
            if (task.getDeadline() > 0 && task.getDeadline() >= dayStart
                    && task.getDeadline() < windowEnd) {
                limitEnd = task.getDeadline();
                limitedByDeadline = true;
            }

            long start = -1L;
            boolean honoured = false;

            // Heure souhaitée
            int preferred = task.getPreferredStartMinutes();
            if (preferred != Task.NO_PREFERRED_TIME) {
                long preferredStart = dayStart + preferred * MIN_MS;
                if (preferredStart >= earliest
                        && preferredStart + durationMs <= limitEnd
                        && isFree(preferredStart, preferredStart + durationMs, busy)) {
                    start = preferredStart;
                    honoured = true;
                }
            }
            if (start < 0) {
                start = findSlot(earliest, limitEnd, durationMs, busy);
            }
            if (start < 0) {
                unplaced.add(new UnplacedTask(task, limitedByDeadline
                        ? UnplacedTask.Reason.NO_ROOM_BEFORE_DEADLINE
                        : UnplacedTask.Reason.NO_ROOM));
                continue;
            }

            long end = start + durationMs;
            busy.add(new long[]{start - breakMs, end + breakMs});

            String explanation = ExplanationBuilder.build(
                    task, start, state, candidate.critical, honoured, dayStart);
            placed.add(new PlannedSlot(task, start, end, candidate.score,
                    candidate.critical, honoured, explanation));
        }

        Collections.sort(placed, (a, b) -> Long.compare(a.getStart(), b.getStart()));
        return new PlanningResult(dayStart, state, placed, unplaced);
    }

    /** Premier créneau libre de la durée voulue, sur la grille de 15 min ; -1 s'il n'y en a pas. */
    private long findSlot(long earliest, long limitEnd, long durationMs, List<long[]> busy) {
        long step = PlanningConfig.GRID_MIN * MIN_MS;
        for (long start = earliest; start + durationMs <= limitEnd; start += step) {
            if (isFree(start, start + durationMs, busy)) {
                return start;
            }
        }
        return -1L;
    }

    /** Vrai si [start, end[ ne chevauche aucun intervalle occupé. */
    private boolean isFree(long start, long end, List<long[]> busy) {
        for (long[] interval : busy) {
            if (start < interval[1] && end > interval[0]) {
                return false;
            }
        }
        return true;
    }

    /** Arrondit à la prochaine ligne de la grille de 15 min. */
    private long alignUp(long time, long dayStart) {
        long grid = PlanningConfig.GRID_MIN * MIN_MS;
        long offset = time - dayStart;
        long steps = (offset + grid - 1) / grid;
        return dayStart + steps * grid;
    }
}