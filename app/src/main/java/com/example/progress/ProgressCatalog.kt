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
     * 32 handcrafted progressive levels across all 4 age groups (8 per group)
     * plus procedural endless generator for unlimited replayability.
     */
    val curatedLevels: List<LevelSpec> = buildList {
        // Cấp 1: Bé Tập Chơi (4-5 tuổi) -> 2x2 & 3x3 Latin
        add(LevelSpec(1, AgeGroup.BEGINNER, 1, "Khởi động 2×2", GridSpec.GRID_2X2, 2, DifficultyTier.EASY, 99, 30))
        add(LevelSpec(2, AgeGroup.BEGINNER, 2, "Tìm bạn Gà Con", GridSpec.GRID_2X2, 2, DifficultyTier.EASY, 99, 30))
        add(LevelSpec(3, AgeGroup.BEGINNER, 3, "Thỏ Hồng dạo chơi", GridSpec.GRID_2X2, 1, DifficultyTier.MEDIUM, 99, 40))
        add(LevelSpec(4, AgeGroup.BEGINNER, 4, "Vườn hoa 3×3", GridSpec.GRID_3X3, 6, DifficultyTier.EASY, 99, 45))
        add(LevelSpec(5, AgeGroup.BEGINNER, 5, "Hàng ngang kỳ diệu", GridSpec.GRID_3X3, 5, DifficultyTier.EASY, 99, 50))
        add(LevelSpec(6, AgeGroup.BEGINNER, 6, "Cột dọc thẳng tắp", GridSpec.GRID_3X3, 4, DifficultyTier.EASY, 99, 55))
        add(LevelSpec(7, AgeGroup.BEGINNER, 7, "Bộ ba thân thiết", GridSpec.GRID_3X3, 3, DifficultyTier.MEDIUM, 99, 60))
        add(LevelSpec(8, AgeGroup.BEGINNER, 8, "Thử thách Bé Tập Chơi", GridSpec.GRID_3X3, 3, DifficultyTier.MEDIUM, 99, 70))

        // Cấp 2: Bé Khám Phá (5-6 tuổi) -> 4x4 (2x2 boxes)
        add(LevelSpec(9, AgeGroup.EXPLORER, 1, "Ngôi nhà 4×4 đầu tiên", GridSpec.GRID_4X4, 11, DifficultyTier.EASY, 6, 75))
        add(LevelSpec(10, AgeGroup.EXPLORER, 2, "Bốn bạn cùng lớp", GridSpec.GRID_4X4, 10, DifficultyTier.EASY, 6, 80))
        add(LevelSpec(11, AgeGroup.EXPLORER, 3, "Khám phá vùng 2×2", GridSpec.GRID_4X4, 9, DifficultyTier.EASY, 5, 85))
        add(LevelSpec(12, AgeGroup.EXPLORER, 4, "Cáo Cam nhanh trí", GridSpec.GRID_4X4, 8, DifficultyTier.MEDIUM, 5, 90))
        add(LevelSpec(13, AgeGroup.EXPLORER, 5, "Suối mát mùa hè", GridSpec.GRID_4X4, 7, DifficultyTier.MEDIUM, 4, 95))
        add(LevelSpec(14, AgeGroup.EXPLORER, 6, "Bí mật ô trống", GridSpec.GRID_4X4, 7, DifficultyTier.MEDIUM, 4, 100))
        add(LevelSpec(15, AgeGroup.EXPLORER, 7, "Đỉnh đồi Gió Mát", GridSpec.GRID_4X4, 6, DifficultyTier.HARD, 3, 110))
        add(LevelSpec(16, AgeGroup.EXPLORER, 8, "Kho báu Khám Phá", GridSpec.GRID_4X4, 5, DifficultyTier.HARD, 3, 120))

        // Cấp 3: Bé Thông Minh (6-8 tuổi) -> 6x6 (2x3 boxes)
        add(LevelSpec(17, AgeGroup.SMART, 1, "Làm quen bảng 6×6", GridSpec.GRID_6X6, 24, DifficultyTier.EASY, 5, 120))
        add(LevelSpec(18, AgeGroup.SMART, 2, "Sáu bạn rừng xanh", GridSpec.GRID_6X6, 22, DifficultyTier.EASY, 5, 130))
        add(LevelSpec(19, AgeGroup.SMART, 3, "Vùng 2×3 thần kỳ", GridSpec.GRID_6X6, 20, DifficultyTier.EASY, 4, 140))
        add(LevelSpec(20, AgeGroup.SMART, 4, "Voi Xanh tinh mắt", GridSpec.GRID_6X6, 18, DifficultyTier.MEDIUM, 4, 150))
        add(LevelSpec(21, AgeGroup.SMART, 5, "Cầu vồng sáu sắc", GridSpec.GRID_6X6, 17, DifficultyTier.MEDIUM, 3, 160))
        add(LevelSpec(22, AgeGroup.SMART, 6, "Thám tử nhí", GridSpec.GRID_6X6, 15, DifficultyTier.MEDIUM, 3, 170))
        add(LevelSpec(23, AgeGroup.SMART, 7, "Mê cung 6×6", GridSpec.GRID_6X6, 14, DifficultyTier.HARD, 2, 185))
        add(LevelSpec(24, AgeGroup.SMART, 8, "Ngôi sao Thông Minh", GridSpec.GRID_6X6, 12, DifficultyTier.HARD, 2, 200))

        // Cấp 4: Siêu Trí Tuệ (8-10 tuổi) -> 9x9 (3x3 boxes)
        add(LevelSpec(25, AgeGroup.GENIUS, 1, "Thế giới 9×9 (Dễ)", GridSpec.GRID_9X9, 48, DifficultyTier.EASY, 5, 210))
        add(LevelSpec(26, AgeGroup.GENIUS, 2, "Đủ 9 người bạn (Dễ)", GridSpec.GRID_9X9, 44, DifficultyTier.EASY, 4, 225))
        add(LevelSpec(27, AgeGroup.GENIUS, 3, "Vườn Dâu Tây (Dễ)", GridSpec.GRID_9X9, 40, DifficultyTier.EASY, 4, 240))
        add(LevelSpec(28, AgeGroup.GENIUS, 4, "Thử thách 9×9 (Vừa)", GridSpec.GRID_9X9, 36, DifficultyTier.MEDIUM, 3, 260))
        add(LevelSpec(29, AgeGroup.GENIUS, 5, "Chiến binh Logic (Vừa)", GridSpec.GRID_9X9, 34, DifficultyTier.MEDIUM, 3, 280))
        add(LevelSpec(30, AgeGroup.GENIUS, 6, "Bậc thầy Gấu Trúc (Vừa)", GridSpec.GRID_9X9, 32, DifficultyTier.MEDIUM, 2, 300))
        add(LevelSpec(31, AgeGroup.GENIUS, 7, "Đỉnh cao Trí Tuệ (Khó)", GridSpec.GRID_9X9, 28, DifficultyTier.HARD, 2, 340))
        add(LevelSpec(32, AgeGroup.GENIUS, 8, "Vương miện Sudoku (Khó)", GridSpec.GRID_9X9, 26, DifficultyTier.HARD, 1, 400))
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
            id = 1000 + playIndex,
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
