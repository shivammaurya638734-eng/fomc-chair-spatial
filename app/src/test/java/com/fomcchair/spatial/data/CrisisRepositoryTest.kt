package com.fomcchair.spatial.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CrisisRepositoryTest {

    @Test
    fun allCasesHaveValidMeetingsChartPointsAndMilestones() {
        assertEquals(4, CrisisRepository.allCases.size)
        CrisisRepository.allCases.forEach { caseItem ->
            assertEquals("Expected 3 meetings for ${caseItem.id}", 3, caseItem.meetings.size)
            assertTrue("Expected rate path for ${caseItem.id}", caseItem.actualRatePath.size >= 3)
            caseItem.meetings.forEachIndexed { idx, meeting ->
                assertEquals(idx + 1, meeting.meetingNumber)
                assertTrue(meeting.chartPoints.size >= 2)
                assertTrue(meeting.rateOptionsBps.isNotEmpty())
                assertEquals(3, meeting.guidanceOptions.size)
                meeting.milestone?.let { ms ->
                    assertTrue(
                        "Milestone index out of range in ${caseItem.id} M${meeting.meetingNumber}",
                        ms.pointIndex in meeting.chartPoints.indices,
                    )
                }
            }
        }
    }

    @Test
    fun liveScenarioOverrideZeroRateDoesNotBumpSubsequentMeetingsAboveZero() {
        val updated = CrisisRepository.withLiveScenarioOverride(
            title = "Zero Rate Floor",
            subtitle = null,
            inflationValue = "0.8%",
            unemploymentValue = "5.5%",
            currentRatePercent = 0.0,
            headline = "Deflation Pressure Deepens",
            taylorRulePercent = null,
            milestoneTitle = null,
            milestoneBody = null,
        )

        assertEquals(0.0, updated.startingRatePercent, 0.0001)
        updated.meetings.forEach { meeting ->
            assertEquals(0.0, meeting.currentRatePercent, 0.0001)
            assertEquals(0.0, meeting.taylorRuleTargetPercent, 0.0001)
        }
        assertTrue(updated.actualRatePath.all { it == 0f })
        assertEquals("Deflation Pressure Deepens", updated.meetings.first().headlines.first())
    }
}
