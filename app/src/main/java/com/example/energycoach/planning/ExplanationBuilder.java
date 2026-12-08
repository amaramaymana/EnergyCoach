package com.example.energycoach.planning;

import com.example.energycoach.entities.Task;
import com.example.energycoach.utils.DateHelper;

/** Construit le texte qui justifie chaque recommandation. */
public final class ExplanationBuilder {

    private ExplanationBuilder() {
    }

    public static String build(Task task, long start, EnergyState state, boolean critical,
                               boolean preferredHonoured, long dayStart) {
        int minutes = (int) ((start - DateHelper.startOfDay(start)) / 60_000L);
        StringBuilder text = new StringBuilder("Nous vous recommandons cette tâche à ")
                .append(DateHelper.formatMinutes(minutes))
                .append(" car ");

        if (critical) {
            text.append(criticalReason(task, dayStart)).append('.');
            if (state.hasData() && state.getEnergy() <= 2) {
                text.append(" Votre énergie déclarée est faible (")
                        .append(state.getEnergy())
                        .append("/5), mais cette tâche ne peut pas attendre.");
            }
        } else if (state.hasData()) {
            text.append("votre niveau d'énergie déclaré est ")
                    .append(energyWord(state.getEnergy()))
                    .append(" (").append(state.getEnergy()).append("/5) et ")
                    .append(effortPhrase(task.getDifficulty()))
                    .append('.');
        } else {
            text.append("sa priorité est ").append(priorityWord(task.getPriority()));
            if (task.getDeadline() > 0) {
                text.append(" et son échéance est le ")
                        .append(DateHelper.formatDate(task.getDeadline()));
            }
            text.append('.');
        }

        if (state.hasData() && state.getFatigue() >= 4) {
            text.append(" Votre fatigue déclarée est élevée (")
                    .append(state.getFatigue())
                    .append("/5) : cela a été pris en compte.");
        }
        if (preferredHonoured) {
            text.append(" Ce créneau correspond à l'heure de disponibilité que vous avez souhaitée.");
        }
        if (state.getStatus() == EnergyState.Status.NONE) {
            text.append(" Aucune saisie énergétique n'est disponible : renseignez votre journal"
                    + " pour affiner les prochaines propositions.");
        } else if (state.getStatus() == EnergyState.Status.STALE) {
            text.append(" Votre dernière saisie énergétique date de plus de ")
                    .append(PlanningConfig.STALE_HOURS)
                    .append(" h : elle n'a pas été utilisée.");
        }
        return text.toString();
    }

    private static String criticalReason(Task task, long dayStart) {
        if (task.getDeadline() > 0) {
            int days = TaskScorer.daysUntilDeadline(task, dayStart);
            if (days < 0) {
                return "son échéance est dépassée";
            } else if (days == 0) {
                return "son échéance est le jour même";
            }
        }
        return "elle est marquée urgente";
    }

    private static String energyWord(int energy) {
        if (energy >= 4) {
            return "élevé";
        } else if (energy <= 2) {
            return "faible";
        }
        return "moyen";
    }

    private static String effortPhrase(int difficulty) {
        if (difficulty == Task.DIFFICULTY_HARD) {
            return "cette tâche demande une concentration importante";
        } else if (difficulty == Task.DIFFICULTY_EASY) {
            return "cette tâche demande peu d'effort";
        }
        return "cette tâche demande un effort modéré";
    }

    private static String priorityWord(int priority) {
        if (priority == Task.PRIORITY_LOW) {
            return "basse";
        } else if (priority == Task.PRIORITY_HIGH) {
            return "haute";
        } else if (priority == Task.PRIORITY_URGENT) {
            return "urgente";
        }
        return "moyenne";
    }
}