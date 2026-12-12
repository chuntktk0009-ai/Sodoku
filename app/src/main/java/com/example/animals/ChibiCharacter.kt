package com.example.animals

import androidx.annotation.DrawableRes
import com.example.R

enum class CharacterMood(val labelVi: String) {
    HAPPY("Vui vẻ"),
    SURPRISED("Ngạc nhiên"),
    CHEERING("Cổ vũ"),
    SAD_MILD("Buồn nhẹ"),
    VICTORY("Chiến thắng")
}

data class ChibiCharacter(
    val id: Int,
    val code: String,
    val nameVi: String,
    val titleVi: String,
    val bioVi: String,
    val cheerLineVi: String,
    @param:DrawableRes val drawableRes: Int,
    val accentColorHex: Long,
    val softBgHex: Long,
    val unlockStarsRequired: Int = 0
)

object ChibiCatalog {
    private val coreCharacters: List<ChibiCharacter> = listOf(
        ChibiCharacter(
            id = 1,
            code = "chick",
            nameVi = "Gà Con",
            titleVi = "Gà Con Nắng Mai",
            bioVi = "Chú gà con vàng ươm thích dậy sớm đếm hạt thóc và giải đố.",
            cheerLineVi = "Chiếp chiếp! Bé làm giỏi lắm!",
            drawableRes = R.drawable.img_animal_chick,
            accentColorHex = 0xFFFFC83D,
            softBgHex = 0xFFFFF5CC,
            unlockStarsRequired = 0
        ),
        ChibiCharacter(
            id = 2,
            code = "bunny",
            nameVi = "Thỏ Hồng",
            titleVi = "Thỏ Hồng Kẹo Bông",
            bioVi = "Bạn thỏ tai dài siêu nhanh nhẹn và rất thích tìm đường đúng.",
            cheerLineVi = "Tuyệt vời! Thỏ Hồng nhảy cẫng lên nè!",
            drawableRes = R.drawable.img_animal_bunny,
            accentColorHex = 0xFFFF7EA8,
            softBgHex = 0xFFFFEBF2,
            unlockStarsRequired = 0
        ),
        ChibiCharacter(
            id = 3,
            code = "bear",
            nameVi = "Gấu Nâu",
            titleVi = "Gấu Nâu Mật Ong",
            bioVi = "Anh gấu ấm áp luôn kiên nhẫn giúp bé suy nghĩ từng bước.",
            cheerLineVi = "Ừm ừm! Gấu Nâu cổ vũ cho bé nhé!",
            drawableRes = R.drawable.img_animal_bear,
            accentColorHex = 0xFFA46A44,
            softBgHex = 0xFFF7ECE3,
            unlockStarsRequired = 0
        ),
        ChibiCharacter(
            id = 4,
            code = "fox",
            nameVi = "Cáo Cam",
            titleVi = "Cáo Cam Tinh Anh",
            bioVi = "Cáo nhỏ thông minh có chiếc đuôi xù thích khám phá quy luật.",
            cheerLineVi = "Tinh mắt quá! Bé tìm ra bí mật rồi!",
            drawableRes = R.drawable.img_animal_fox,
            accentColorHex = 0xFFFF8838,
            softBgHex = 0xFFFFEFE2,
            unlockStarsRequired = 3
        ),
        ChibiCharacter(
            id = 5,
            code = "frog",
            nameVi = "Ếch Xanh",
            titleVi = "Ếch Xanh Lá Sen",
            bioVi = "Bạn ếch vui tính hay nhảy trên lá sen tìm những ô còn thiếu.",
            cheerLineVi = "Ộp ộp! Thêm một bước nữa thật chuẩn!",
            drawableRes = R.drawable.img_animal_frog,
            accentColorHex = 0xFF47C882,
            softBgHex = 0xFFE6FAEE,
            unlockStarsRequired = 8
        ),
        ChibiCharacter(
            id = 6,
            code = "elephant",
            nameVi = "Voi Xanh",
            titleVi = "Voi Con Mây Trời",
            bioVi = "Voi xanh hiền lành có trí nhớ siêu phàm không bao giờ nhầm lẫn.",
            cheerLineVi = "Trí nhớ siêu đỉnh! Bé thông minh quá!",
            drawableRes = R.drawable.img_animal_elephant,
            accentColorHex = 0xFF59B4FF,
            softBgHex = 0xFFE6F4FF,
            unlockStarsRequired = 14
        ),
        ChibiCharacter(
            id = 7,
            code = "cat",
            nameVi = "Mèo Trắng",
            titleVi = "Mèo Bông Nơ Hồng",
            bioVi = "Bé mèo trắng dịu dàng thích ngắm sao và sắp xếp mọi thứ gọn gàng.",
            cheerLineVi = "Meo meo! Gọn gàng và đẹp quá đi!",
            drawableRes = R.drawable.img_animal_cat,
            accentColorHex = 0xFFFF7A95,
            softBgHex = 0xFFFFEFF3,
            unlockStarsRequired = 22
        ),
        ChibiCharacter(
            id = 8,
            code = "panda",
            nameVi = "Gấu Trúc",
            titleVi = "Gấu Trúc Rừng Tre",
            bioVi = "Bạn gấu trúc mũm mĩm luôn bình tĩnh vượt qua các bảng 9×9.",
            cheerLineVi = "Hoan hô! Gấu Trúc vỗ tay khen bé!",
            drawableRes = R.drawable.img_animal_panda,
            accentColorHex = 0xFF5D6673,
            softBgHex = 0xFFF0F3F7,
            unlockStarsRequired = 30
        ),
        ChibiCharacter(
            id = 9,
            code = "strawberry",
            nameVi = "Dâu Tây",
            titleVi = "Dâu Tây Ngọt Ngào",
            bioVi = "Bé Dâu Tây đỏ mọng là nhân vật đặc biệt hoàn thiện bộ 9 người bạn.",
            cheerLineVi = "Ngọt ngào quá! Bé sắp về đích rồi!",
            drawableRes = R.drawable.img_animal_strawberry,
            accentColorHex = 0xFFEF4D5B,
            softBgHex = 0xFFFFEAEB,
            unlockStarsRequired = 40
        )
    )

    private val extraCharacters = mutableListOf<ChibiCharacter>()

    /** Allows future expansion packs to add additional Chibi characters cleanly. */
    fun registerExtraCharacters(pack: List<ChibiCharacter>) {
        pack.forEach { candidate ->
            if (coreCharacters.none { it.id == candidate.id } && extraCharacters.none { it.id == candidate.id }) {
                extraCharacters.add(candidate)
            }
        }
    }

    val allCharacters: List<ChibiCharacter>
        get() = coreCharacters + extraCharacters

    fun byId(id: Int): ChibiCharacter? = allCharacters.find { it.id == id }

    fun activeSetForGridSize(gridSize: Int): List<ChibiCharacter> =
        coreCharacters.take(gridSize.coerceIn(1, 9))
}
