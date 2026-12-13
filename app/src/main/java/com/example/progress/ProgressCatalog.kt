package com.example.progress

import com.example.sudoku.DifficultyTier
import com.example.sudoku.GridSpec

enum class AgeGroup(
    val code: String,
    val titleVi: String,
    val ageRangeVi: String,
    val subtitleVi: String,
    val badgeColorHex: Long
) {
    BEGINNER(
        code = "BEGINNER",
        titleVi = "Cấp 1: Bé Tập Chơi",
        ageRangeVi = "4–5 tuổi",
        subtitleVi = "Bảng 2×2 & 3×3 làm quen quy luật hàng và cột",
        badgeColorHex = 0xFFFFC93C
    ),
    EXPLORER(
        code = "EXPLORER",
        titleVi = "Cấp 2: Bé Khám Phá",
        ageRangeVi = "5–6 tuổi",
        subtitleVi = "Bảng 4×4 chia vùng 2×2 vui nhộn",
        badgeColorHex = 0xFF4CD495
    ),
    SMART(
        code = "SMART",
        titleVi = "Cấp 3: Bé Thông Minh",
        ageRangeVi = "6–8 tuổi",
        subtitleVi = "Bảng 6×6 chia vùng 2×3 rèn tư duy logic",
        badgeColorHex = 0xFF5BB6FF
    ),
    GENIUS(
        code = "GENIUS",
        titleVi = "Cấp 4: Siêu Trí Tuệ",
        ageRangeVi = "8–10 tuổi",
        subtitleVi = "Bảng 9×9 đầy đủ quy tắc Sudoku cổ điển",
        badgeColorHex = 0xFFFF6B8B
    )
}

enum class SupportMode(
    val titleVi: String,
    val descVi: String
) {
    EASY("Dễ — Hướng dẫn trực tiếp", "ChiBi hướng dẫn từng bước và nhắc ngay nhẹ nhàng."),
    NORMAL("Bình thường — Báo khi sai", "Báo nhẹ nhàng khi đặt trùng hàng, cột hoặc vùng."),
    CHALLENGE("Thử thách — Tự kiểm tra", "Không báo sai ngay; bé tự kiểm tra hoặc hoàn thành!")
}

data class LevelSpec(
    val id: Int,
    val ageGroup: AgeGroup,
    val levelNumberInGroup: Int,
    val titleVi: String,
    val gridSpec: GridSpec,
    val targetClues: Int,
    val difficultyTier: DifficultyTier,
    val maxHints: Int,
    val rewardPoints: Int,
    val isEndlessGenerated: Boolean = false
)

data class WorldZone(
    val id: String,
    val nameVi: String,
    val descriptionVi: String,
    val requiredStars: Int,
    val ageGroup: AgeGroup,
    val mascotId: Int,
    val colorHex: Long
)

data class StickerItem(
    val id: String,
    val titleVi: String,
    val unlockConditionVi: String,
    val mascotId: Int,
    val badgeColorHex: Long
)

data class AchievementBadge(
    val id: String,
    val titleVi: String,
    val descriptionVi: String,
    val targetValue: Int,
    val colorHex: Long
)

object ProgressCatalog {

    /**
     * 120 progressive levels across all 4 age groups (30 levels per age group)
     * plus procedural endless generator for unlimited replayability.
     */
    val curatedLevels: List<LevelSpec> = buildList {
        val beginnerTitles = listOf(
            "Khởi động 2×2", "Tìm bạn Gà Con", "Thỏ Hồng dạo chơi", "Gấu Nâu ăn mật",
            "Nắng mai rực rỡ", "Đám mây bông", "Hoa cúc nhỏ xinh", "Bước đầu tự tin",
            "Vườn hoa 3×3", "Hàng ngang kỳ diệu", "Cột dọc thẳng tắp", "Bộ ba thân thiết",
            "Cánh đồng gió mát", "Đôi bạn cùng tiến", "Vòng tròn kẹo ngọt", "Hồ sen buổi sáng",
            "Ngôi nhà nhỏ xinh", "Bướm vàng bay lượn", "Cầu trượt công viên", "Trò chơi xếp hình",
            "Chiếc dù sắc màu", "Bữa tiệc trà chiều", "Đèn lồng lung linh", "Bầu trời đầy sao",
            "Chuyến tàu tuổi thơ", "Khu vườn bí mật", "Nốt nhạc vui tươi", "Đỉnh đồi chong chóng",
            "Khám phá ô trống", "Nhà vô địch Tập Chơi"
        )
        for (n in 1..30) {
            val is2x2 = n <= 8
            val grid = if (is2x2) GridSpec.GRID_2X2 else GridSpec.GRID_3X3
            val clues = if (is2x2) {
                when {
                    n <= 5 -> 2
                    else -> 1
                }
            } else {
                when {
                    n <= 13 -> 6
                    n <= 19 -> 5
                    n <= 25 -> 4
                    else -> 3
                }
            }
            val tier = if ((is2x2 && n <= 5) || (!is2x2 && n <= 22)) DifficultyTier.EASY else DifficultyTier.MEDIUM
            add(
                LevelSpec(
                    id = n,
                    ageGroup = AgeGroup.BEGINNER,
                    levelNumberInGroup = n,
                    titleVi = beginnerTitles[n - 1],
                    gridSpec = grid,
                    targetClues = clues,
                    difficultyTier = tier,
                    maxHints = 99,
                    rewardPoints = 25 + n * 2
                )
            )
        }

        val explorerTitles = listOf(
            "Ngôi nhà 4×4 đầu tiên", "Bốn bạn cùng lớp", "Khám phá vùng 2×2", "Cáo Cam nhanh trí",
            "Suối mát mùa hè", "Bí mật ô trống", "Đỉnh đồi Gió Mát", "Thung lũng hoa hồng",
            "Đoàn tàu kẹo dẻo", "Bốn mùa rực rỡ", "Sân chơi cầu vồng", "Đảo ngọc xanh biếc",
            "Chiếc hộp phép thuật", "Ếch Xanh nhảy múa", "Cánh buồm ra khơi", "Khu rừng cổ tích",
            "Bầu trời khinh khí cầu", "Vườn táo chín đỏ", "Ốc đảo yên bình", "Cây cầu gỗ nhỏ",
            "Hang động pha lê", "Trạm vũ trụ mini", "Lâu đài cát biển", "Ngọn hải đăng sáng",
            "Đêm hội trăng rằm", "Chuyến phiêu lưu mới", "Thám tử 4×4 tài ba", "Đường đua tốc độ",
            "Đỉnh núi tuyết trắng", "Kho báu Khám Phá"
        )
        for (n in 1..30) {
            val clues = when {
                n <= 5 -> 11
                n <= 10 -> 10
                n <= 15 -> 9
                n <= 20 -> 8
                n <= 25 -> 7
                n <= 28 -> 6
                else -> 5
            }
            val tier = when {
                n <= 10 -> DifficultyTier.EASY
                n <= 22 -> DifficultyTier.MEDIUM
                else -> DifficultyTier.HARD
            }
            val hints = when (tier) {
                DifficultyTier.EASY -> 6
                DifficultyTier.MEDIUM -> 4
                DifficultyTier.HARD -> 3
            }
            add(
                LevelSpec(
                    id = 30 + n,
                    ageGroup = AgeGroup.EXPLORER,
                    levelNumberInGroup = n,
                    titleVi = explorerTitles[n - 1],
                    gridSpec = GridSpec.GRID_4X4,
                    targetClues = clues,
                    difficultyTier = tier,
                    maxHints = hints,
                    rewardPoints = 70 + n * 3
                )
            )
        }

        val smartTitles = listOf(
            "Làm quen bảng 6×6", "Sáu bạn rừng xanh", "Vùng 2×3 thần kỳ", "Voi Xanh tinh mắt",
            "Cầu vồng sáu sắc", "Thám tử nhí", "Mê cung 6×6", "Khu rừng trúc xanh",
            "Chuyến du hành sao Hỏa", "Đại dương kỳ thú", "Bản giao hưởng rừng", "Vườn bách thú vui",
            "Thị trấn bánh ngọt", "Hành tinh kẹo bông", "Sáu ngọn đèn sáng", "Đoàn thám hiểm nhỏ",
            "Đấu trường trí tuệ", "Bí ẩn kim tự tháp", "Mật mã hoa anh đào", "Cánh cổng thời gian",
            "Ngọn gió phương Bắc", "Dòng sông ngân hà", "Phòng thí nghiệm vui", "Học viện ChiBi",
            "Thử thách sáu chiều", "Chiến lược gia nhí", "Đỉnh cao suy luận", "Chìa khóa vàng",
            "Bản đồ kho báu 6×6", "Ngôi sao Thông Minh"
        )
        for (n in 1..30) {
            val clues = when {
                n <= 4 -> 25
                n <= 8 -> 23
                n <= 12 -> 21
                n <= 16 -> 19
                n <= 20 -> 17
                n <= 24 -> 15
                n <= 28 -> 13
                else -> 12
            }
            val tier = when {
                n <= 10 -> DifficultyTier.EASY
                n <= 22 -> DifficultyTier.MEDIUM
                else -> DifficultyTier.HARD
            }
            val hints = when (tier) {
                DifficultyTier.EASY -> 5
                DifficultyTier.MEDIUM -> 3
                DifficultyTier.HARD -> 2
            }
            add(
                LevelSpec(
                    id = 60 + n,
                    ageGroup = AgeGroup.SMART,
                    levelNumberInGroup = n,
                    titleVi = smartTitles[n - 1],
                    gridSpec = GridSpec.GRID_6X6,
                    targetClues = clues,
                    difficultyTier = tier,
                    maxHints = hints,
                    rewardPoints = 115 + n * 4
                )
            )
        }

        val geniusTitles = listOf(
            "Thế giới 9×9", "Đủ 9 người bạn", "Vườn Dâu Tây", "Khởi đầu Siêu Trí Tuệ",
            "Chín hành tinh xanh", "Học viện Logic", "Dải ngân hà rực rỡ", "Vườn hoa chín sắc",
            "Mèo Trắng thông thái", "Gấu Trúc điềm tĩnh", "Thử thách 9×9 (Vừa)", "Chiến binh Logic",
            "Bậc thầy Gấu Trúc", "Mật mã cầu vồng", "Pháo đài pha lê", "Chinh phục bầu trời",
            "Đảo Dâu Tây kỳ bí", "Hội đồng chín bạn", "Bản đồ trí nhớ", "Mê cung bất tận",
            "Đấu trí đỉnh cao", "Sức mạnh tư duy", "Vượt qua giới hạn", "Ngôi sao phương Đông",
            "Thiên tài Sudoku", "Đỉnh cao Trí Tuệ", "Chiến thắng bản thân", "Chìa khóa kim cương",
            "Huyền thoại 9×9", "Vương miện Sudoku"
        )
        for (n in 1..30) {
            val clues = when {
                n <= 4 -> 48
                n <= 8 -> 44
                n <= 12 -> 40
                n <= 16 -> 37
                n <= 20 -> 34
                n <= 24 -> 31
                n <= 28 -> 28
                else -> 26
            }
            val tier = when {
                n <= 10 -> DifficultyTier.EASY
                n <= 22 -> DifficultyTier.MEDIUM
                else -> DifficultyTier.HARD
            }
            val hints = when {
                tier == DifficultyTier.EASY -> 4
                tier == DifficultyTier.MEDIUM -> 3
                n <= 26 -> 2
                else -> 1
            }
            add(
                LevelSpec(
                    id = 90 + n,
                    ageGroup = AgeGroup.GENIUS,
                    levelNumberInGroup = n,
                    titleVi = "${geniusTitles[n - 1]} (${tier.labelVi})",
                    gridSpec = GridSpec.GRID_9X9,
                    targetClues = clues,
                    difficultyTier = tier,
                    maxHints = hints,
                    rewardPoints = 200 + n * 7
                )
            )
        }
    }

    fun levelById(id: Int): LevelSpec? = curatedLevels.find { it.id == id }

    fun createEndlessLevel(
        ageGroup: AgeGroup,
        difficultyTier: DifficultyTier,
        playIndex: Int
    ): LevelSpec {
        val (spec, clues, hints, pts) = when (ageGroup) {
            AgeGroup.BEGINNER -> {
                val g = if (difficultyTier == DifficultyTier.EASY) GridSpec.GRID_2X2 else GridSpec.GRID_3X3
                val c = if (g == GridSpec.GRID_2X2) 2 else if (difficultyTier == DifficultyTier.MEDIUM) 4 else 3
                Quadruple(g, c, 99, 55)
            }
            AgeGroup.EXPLORER -> {
                val c = when (difficultyTier) {
                    DifficultyTier.EASY -> 10
                    DifficultyTier.MEDIUM -> 7
                    DifficultyTier.HARD -> 5
                }
                Quadruple(GridSpec.GRID_4X4, c, 4, 95)
            }
            AgeGroup.SMART -> {
                val c = when (difficultyTier) {
                    DifficultyTier.EASY -> 22
                    DifficultyTier.MEDIUM -> 17
                    DifficultyTier.HARD -> 13
                }
                Quadruple(GridSpec.GRID_6X6, c, 3, 165)
            }
            AgeGroup.GENIUS -> {
                val c = when (difficultyTier) {
                    DifficultyTier.EASY -> 44
                    DifficultyTier.MEDIUM -> 34
                    DifficultyTier.HARD -> 27
                }
                Quadruple(GridSpec.GRID_9X9, c, 2, 280)
            }
        }
        return LevelSpec(
            id = 10000 + playIndex,
            ageGroup = ageGroup,
            levelNumberInGroup = playIndex,
            titleVi = "Đề ngẫu nhiên ${spec.displayName} (${difficultyTier.labelVi})",
            gridSpec = spec,
            targetClues = clues,
            difficultyTier = difficultyTier,
            maxHints = hints,
            rewardPoints = pts,
            isEndlessGenerated = true
        )
    }

    val worldZones: List<WorldZone> = listOf(
        WorldZone(
            id = "meadow",
            nameVi = "Đồng Cỏ Gà Con",
            descriptionVi = "Vùng đất nắng ấm cho bé mới bắt đầu làm quen 2×2 và 3×3.",
            requiredStars = 0,
            ageGroup = AgeGroup.BEGINNER,
            mascotId = 1,
            colorHex = 0xFFFFF0BA
        ),
        WorldZone(
            id = "valley",
            nameVi = "Thung Lũng Thỏ Hồng",
            descriptionVi = "Những ô vuông 4×4 rực rỡ sắc màu đang chờ bé khám phá.",
            requiredStars = 8,
            ageGroup = AgeGroup.EXPLORER,
            mascotId = 2,
            colorHex = 0xFFFFE1EC
        ),
        WorldZone(
            id = "bamboo",
            nameVi = "Khu Rừng Gấu Trúc",
            descriptionVi = "Thử thách trí thông minh cùng bảng 6×6 xanh mát.",
            requiredStars = 20,
            ageGroup = AgeGroup.SMART,
            mascotId = 8,
            colorHex = 0xFFDCF6E8
        ),
        WorldZone(
            id = "rainbow",
            nameVi = "Đảo Cầu Vồng Dâu Tây",
            descriptionVi = "Vương quốc 9×9 dành cho các Siêu Trí Tuệ nhí!",
            requiredStars = 36,
            ageGroup = AgeGroup.GENIUS,
            mascotId = 9,
            colorHex = 0xFFE3F2FF
        )
    )

    val stickers: List<StickerItem> = listOf(
        StickerItem("stk_first_win", "Ngôi Sao Đầu Tiên", "Hoàn thành màn chơi đầu tiên", 1, 0xFFFFD866),
        StickerItem("stk_3_stars", "Bé Cẩn Thận", "Đạt 3 sao ở một màn bất kỳ", 2, 0xFFFF9EC0),
        StickerItem("stk_c1_done", "Bạn Của Gà Con", "Vượt qua 5 màn Cấp 1", 3, 0xFFE6B89C),
        StickerItem("stk_explorer", "Nhà Thám Hiểm 4×4", "Hoàn thành màn đầu Cấp 2", 4, 0xFFFFB27D),
        StickerItem("stk_number_wiz", "Phù Thủy Con Số", "Thắng 1 màn bằng Chế độ Số", 5, 0xFF8BE0B3),
        StickerItem("stk_no_hint", "Tự Lập Siêu Đỉnh", "Thắng 1 màn không dùng gợi ý", 6, 0xFF8CCAFF),
        StickerItem("stk_smart_6x6", "Thám Tử 6×6", "Hoàn thành màn đầu Cấp 3", 7, 0xFFFFAEC0),
        StickerItem("stk_20_stars", "Chủ Vườn Sao Sáng", "Thu thập đủ 20 ngôi sao", 8, 0xFFB8C4D4),
        StickerItem("stk_genius_9x9", "Siêu Trí Tuệ 9×9", "Hoàn thành màn đầu Cấp 4", 9, 0xFFFF8F9B),
        StickerItem("stk_endless", "Phiêu Lưu Bất Tận", "Hoàn thành 1 đề tự động sinh", 1, 0xFFFFE58A),
        StickerItem("stk_40_stars", "Hiệp Sĩ Cầu Vồng", "Thu thập đủ 40 ngôi sao", 9, 0xFFFFA5B0),
        StickerItem("stk_master_all", "Nhà Vô Địch ChiBi", "Thu thập đủ 60 ngôi sao", 6, 0xFF9AD5FF)
    )

    val badges: List<AchievementBadge> = listOf(
        AchievementBadge("bdg_levels_5", "Bước Chân Đầu", "Hoàn thành 5 màn chơi", 5, 0xFFFFC93C),
        AchievementBadge("bdg_levels_15", "Nhà Tư Duy Nhí", "Hoàn thành 15 màn chơi", 15, 0xFF4CD495),
        AchievementBadge("bdg_stars_30", "Bầu Trời Ngàn Sao", "Đạt tổng cộng 30 ngôi sao", 30, 0xFF5BB6FF),
        AchievementBadge("bdg_no_hint_5", "Trí Tuệ Độc Lập", "Thắng 5 màn không dùng gợi ý", 5, 0xFFFF9654),
        AchievementBadge("bdg_num_mode_3", "Yêu Thích Con Số", "Thắng 3 màn ở Chế độ Số", 3, 0xFFA07BFF),
        AchievementBadge("bdg_endless_3", "Khám Phá Vô Tận", "Giải 3 đề tự động sinh", 3, 0xFFFF6B8B)
    )

    private data class Quadruple<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
}
