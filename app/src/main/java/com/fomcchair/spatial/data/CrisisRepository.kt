package com.fomcchair.spatial.data

import com.fomcchair.spatial.model.CrisisCase
import com.fomcchair.spatial.model.FomcMeeting
import com.fomcchair.spatial.model.KpiMetric
import com.fomcchair.spatial.model.MilestonePopupData
import com.fomcchair.spatial.model.ScorecardMetrics

object CrisisRepository {

    val crisis2008: CrisisCase = CrisisCase(
        id = "gfc_2008",
        yearLabel = "2008",
        title = "2008 Global Financial Crisis",
        subtitle = "CASE 01: GLOBAL FINANCIAL CRISIS",
        startingRatePercent = 2.00,
        actualFedScore = ScorecardMetrics(
            inflationControl = 76,
            employmentProtection = 64,
            marketStability = 82,
        ),
        meetings = listOf(
            FomcMeeting(
                meetingNumber = 1,
                totalMeetings = 3,
                dateLabel = "SEPT 2008",
                shortDate = "Sept 08",
                caseBadge = "CASE 01: GLOBAL FINANCIAL CRISIS",
                currentRatePercent = 2.00,
                actualBpsChange = -50,
                taylorRuleTargetPercent = 1.75,
                kpis = listOf(
                    KpiMetric(
                        label = "Inflation:",
                        value = "4.9%",
                        subtitle = "CPI YoY",
                    ),
                    KpiMetric(
                        label = "Unemployment:",
                        value = "6.1%",
                        subtitle = "Aug 2008",
                    ),
                    KpiMetric(
                        label = "S&P 500:",
                        value = "-18%",
                        subtitle = "YTD",
                        isNegative = true,
                    ),
                ),
                chartTitle = "MARKET INDEX TREND (2008)",
                chartPoints = listOf(
                    1285f, 1272f, 1255f, 1266f, 1244f, 1228f, 1240f, 1242f,
                    1224f, 1208f, 1236f, 1258f, 1246f, 1264f, 1276f, 1252f,
                    1268f, 1248f, 1222f, 1234f, 1212f, 1192f, 1204f, 1168f,
                    1134f, 1118f, 1142f, 1112f, 1086f, 1106f, 1094f, 1072f,
                ),
                chartXAxisLabels = listOf("JUL 08", "AUG 08", "SEP 08", "OCT 08"),
                milestone = MilestonePopupData(
                    pointIndex = 24,
                    dateLabel = "Sept 15",
                    title = "SEPT 15 · LEHMAN COLLAPSE",
                    benchmarkBadge = "Taylor Rule Benchmark: 1.75%",
                    body = "Overnight interbank lending froze globally within hours. Markets priced an emergency liquidity cut.",
                ),
                headlines = listOf(
                    "Lehman Brothers Files for Bankruptcy",
                    "Credit Markets Freeze Across Wall Street",
                    "Interbank Lending Halts as Libor Spikes",
                ),
                rateOptionsBps = listOf(-100, -50, 0, 50, 75),
                guidanceOptions = listOf("Whatever It Takes", "Data-Dependent", "Fight Inflation"),
                minutesQuote = "\"We are facing an unprecedented systemic liquidity freeze... bold action is required.\"",
                minutesAttribution = "— FOMC Minutes, Sept 2008",
            ),
            FomcMeeting(
                meetingNumber = 2,
                totalMeetings = 3,
                dateLabel = "OCT 2008",
                shortDate = "Oct 08",
                caseBadge = "CASE 01: GLOBAL FINANCIAL CRISIS",
                currentRatePercent = 1.50,
                actualBpsChange = -50,
                taylorRuleTargetPercent = 1.00,
                kpis = listOf(
                    KpiMetric(
                        label = "Inflation:",
                        value = "3.7%",
                        subtitle = "CPI YoY",
                    ),
                    KpiMetric(
                        label = "Unemployment:",
                        value = "6.5%",
                        subtitle = "Oct 2008",
                    ),
                    KpiMetric(
                        label = "S&P 500:",
                        value = "-34%",
                        subtitle = "YTD",
                        isNegative = true,
                    ),
                ),
                chartTitle = "MARKET INDEX TREND (OCT 2008)",
                chartPoints = listOf(
                    1162f, 1140f, 1110f, 1096f, 1055f, 1020f, 992f, 1018f,
                    984f, 945f, 908f, 932f, 968f, 942f, 916f, 898f,
                    925f, 904f, 876f, 894f, 912f, 940f, 930f, 956f,
                    948f, 922f, 938f, 962f, 950f, 934f, 942f, 928f,
                ),
                chartXAxisLabels = listOf("SEP 08", "EARLY OCT", "MID OCT", "NOV 08"),
                milestone = MilestonePopupData(
                    pointIndex = 10,
                    dateLabel = "Oct 8",
                    title = "OCT 8 · COORDINATED GLOBAL CUT",
                    benchmarkBadge = "Taylor Rule Benchmark: 1.00%",
                    body = "Six major central banks cut rates simultaneously to reopen commercial paper funding channels.",
                ),
                headlines = listOf(
                    "Central Banks Coordinate Emergency Rate Cut",
                    "TARP Rescue Package Signed Into Law",
                    "Commercial Paper Market Requires Backstop",
                ),
                rateOptionsBps = listOf(-100, -50, 0, 50, 75),
                guidanceOptions = listOf("Whatever It Takes", "Data-Dependent", "Fight Inflation"),
                minutesQuote = "\"Intensification of the financial crisis has severely weakened the outlook for economic activity.\"",
                minutesAttribution = "— FOMC Statement, Oct 2008",
            ),
            FomcMeeting(
                meetingNumber = 3,
                totalMeetings = 3,
                dateLabel = "DEC 2008",
                shortDate = "Dec 08",
                caseBadge = "CASE 01: GLOBAL FINANCIAL CRISIS",
                currentRatePercent = 1.00,
                actualBpsChange = -75,
                taylorRuleTargetPercent = 0.25,
                kpis = listOf(
                    KpiMetric(
                        label = "Inflation:",
                        value = "0.1%",
                        subtitle = "CPI YoY",
                    ),
                    KpiMetric(
                        label = "Unemployment:",
                        value = "7.2%",
                        subtitle = "Dec 2008",
                    ),
                    KpiMetric(
                        label = "S&P 500:",
                        value = "-38%",
                        subtitle = "YTD",
                        isNegative = true,
                    ),
                ),
                chartTitle = "MARKET INDEX TREND (Q4 2008)",
                chartPoints = listOf(
                    968f, 945f, 922f, 904f, 882f, 858f, 840f, 816f,
                    792f, 752f, 774f, 808f, 842f, 868f, 854f, 876f,
                    890f, 872f, 864f, 884f, 898f, 886f, 872f, 892f,
                    896f, 878f, 868f, 874f, 882f, 876f, 888f, 903f,
                ),
                chartXAxisLabels = listOf("NOV 08", "LATE NOV", "MID DEC", "JAN 09"),
                milestone = MilestonePopupData(
                    pointIndex = 20,
                    dateLabel = "Dec 16",
                    title = "DEC 16 · ZERO LOWER BOUND",
                    benchmarkBadge = "Taylor Rule Benchmark: 0.25%",
                    body = "With rates nearing zero, forward guidance and balance-sheet support became primary policy tools.",
                ),
                headlines = listOf(
                    "Payrolls Plunge 533,000 in Single Month",
                    "Deflation Risk Emerges as Oil Collapses",
                    "Fed Signals Rates Low for Extended Period",
                ),
                rateOptionsBps = listOf(-100, -50, 0, 50, 75),
                guidanceOptions = listOf("Whatever It Takes", "Data-Dependent", "Fight Inflation"),
                minutesQuote = "\"Weak economic conditions are likely to warrant exceptionally low levels of the federal funds rate.\"",
                minutesAttribution = "— FOMC Statement, Dec 2008",
            ),
        ),
    )

    val allCases: List<CrisisCase> = listOf(crisis2008)

    fun getCaseById(id: String): CrisisCase = allCases.firstOrNull { it.id == id } ?: crisis2008
}
