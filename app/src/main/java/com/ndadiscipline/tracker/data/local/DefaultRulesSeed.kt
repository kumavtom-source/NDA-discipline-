package com.ndadiscipline.tracker.data.local

import com.ndadiscipline.tracker.data.local.entity.RuleEntity
import com.ndadiscipline.tracker.domain.model.DisciplineCategory

object DefaultRulesSeed {

    fun createDefaultRules(): List<RuleEntity> {
        val rules = mutableListOf<RuleEntity>()

        val personalConduct = listOf(
            "No hands in pockets during formal situations.",
            "Maintain balanced body weight while standing at attention.",
            "Maintain upright posture.",
            "Avoid unnecessary leaning against walls.",
            "Walk with awareness.",
            "Maintain appropriate eye contact.",
            "Keep clothes neat.",
            "Keep shoes clean.",
            "Keep belongings organised.",
            "Never litter."
        )

        val mentalDiscipline = listOf(
            "Don't make excuses for avoidable mistakes.",
            "Accept constructive criticism.",
            "Speak clearly.",
            "Speak respectfully.",
            "Don't interrupt unnecessarily.",
            "Take responsibility for actions.",
            "Fulfil promises.",
            "Control unnecessary phone usage.",
            "Remain calm under ordinary pressure.",
            "Finish tasks you start."
        )

        val academicDiscipline = listOf(
            "Complete daily study targets.",
            "Practise Mathematics according to the plan.",
            "Revise previous topics.",
            "Practise NDA questions.",
            "Complete school assignments.",
            "Keep study materials organised.",
            "Avoid unnecessary distractions."
        )

        val physicalDiscipline = listOf(
            "Complete planned physical training.",
            "Maintain correct exercise technique.",
            "Follow a consistent sleep schedule.",
            "Maintain personal hygiene.",
            "Follow planned recovery days.",
            "Maintain a balanced diet.",
            "Track running progress."
        )

        fun appendCategory(category: DisciplineCategory, items: List<String>) {
            items.forEachIndexed { index, title ->
                rules.add(
                    RuleEntity(
                        category = category,
                        title = title,
                        sortOrder = index + 1,
                        isCustom = false,
                        isActive = true
                    )
                )
            }
        }

        appendCategory(DisciplineCategory.PERSONAL_CONDUCT, personalConduct)
        appendCategory(DisciplineCategory.MENTAL_DISCIPLINE, mentalDiscipline)
        appendCategory(DisciplineCategory.ACADEMIC_DISCIPLINE, academicDiscipline)
        appendCategory(DisciplineCategory.PHYSICAL_DISCIPLINE, physicalDiscipline)

        return rules
    }
}
