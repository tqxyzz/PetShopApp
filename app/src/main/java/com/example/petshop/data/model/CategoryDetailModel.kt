package com.example.petshop.data.model

data class SubCategoryItem(
    val name: String,
    val emoji: String
)

data class CategoryGroup(
    val title: String,
    val items: List<SubCategoryItem>
)

data class SidebarCategory(
    val id: String,
    val title: String,
    val emoji: String,
    val isSelected: Boolean = false
)

val sampleSidebarCategories = listOf(
    SidebarCategory("cat_1", "Dành cho Cún", "🐶", true),
    SidebarCategory("cat_2", "Dành cho Mèo", "🐱"),
    SidebarCategory("cat_3", "Thức ăn khô", "🧱"),
    SidebarCategory("cat_4", "Pate & Đồ ướt", "🥫"),
    SidebarCategory("cat_5", "Bánh thưởng", "🍪"),
    SidebarCategory("cat_6", "Cát & Vệ sinh", "🧹"),
    SidebarCategory("cat_7", "Đồ chơi", "🎾"),
    SidebarCategory("cat_8", "Chuồng & Nệm", "🏠"),
    SidebarCategory("cat_9", "Dây & Vòng cổ", "🦮")
)

val dogCategoryGroups = listOf(
    CategoryGroup(
        title = "Thức ăn & Dinh dưỡng Cún",
        items = listOf(
            SubCategoryItem("Thức ăn hạt", "🍚"),
            SubCategoryItem("Hạt cho Chó", "🐕"),
            SubCategoryItem("Canxi & Xương gặm", "🦴"),
            SubCategoryItem("Bánh thưởng Cún", "🍪")
        )
    ),
    CategoryGroup(
        title = "Đồ dùng & Phụ kiện Cún",
        items = listOf(
            SubCategoryItem("Vòng cổ dắt", "🦮"),
            SubCategoryItem("Bát ăn cho chó", "🥣"),
            SubCategoryItem("Chuồng đệm", "🏠"),
            SubCategoryItem("Sữa tắm cho chó", "🧴")
        )
    )
)

val catCategoryGroups = listOf(
    CategoryGroup(
        title = "Thức ăn & Dinh dưỡng Mèo",
        items = listOf(
            SubCategoryItem("Hạt cho Mèo", "🐱"),
            SubCategoryItem("Pate & Ướt", "🥫"),
            SubCategoryItem("Súp thưởng Ciao", "🐟"),
            SubCategoryItem("Cỏ mèo & Snack", "🌿")
        )
    ),
    CategoryGroup(
        title = "Cát vệ sinh & Đồ dùng Mèo",
        items = listOf(
            SubCategoryItem("Cát vệ sinh", "🧹"),
            SubCategoryItem("Cát Tofu", "🌱"),
            SubCategoryItem("Trụ cào móng", "🍄"),
            SubCategoryItem("Đệm ngủ bơ", "🛏️")
        )
    )
)

val dryFoodCategoryGroups = listOf(
    CategoryGroup(
        title = "Thức ăn hạt cao cấp",
        items = listOf(
            SubCategoryItem("Hạt cho Mèo", "🐱"),
            SubCategoryItem("Hạt cho Chó", "🐕"),
            SubCategoryItem("Thức ăn hạt", "🍚")
        )
    )
)

val pateCategoryGroups = listOf(
    CategoryGroup(
        title = "Pate & Thức ăn tươi",
        items = listOf(
            SubCategoryItem("Pate & Ướt", "🥫"),
            SubCategoryItem("Súp thưởng Ciao", "🐟")
        )
    )
)

val litterCategoryGroups = listOf(
    CategoryGroup(
        title = "Cát vệ sinh & Khử mùi",
        items = listOf(
            SubCategoryItem("Cát vệ sinh", "🧹"),
            SubCategoryItem("Cát Tofu", "🌱")
        )
    )
)

val toyCategoryGroups = listOf(
    CategoryGroup(
        title = "Đồ chơi & Giải trí",
        items = listOf(
            SubCategoryItem("Phụ kiện chơi", "🎾"),
            SubCategoryItem("Trụ cào móng", "🍄")
        )
    )
)

val bedCategoryGroups = listOf(
    CategoryGroup(
        title = "Chuồng, Nệm & Ổ nằm",
        items = listOf(
            SubCategoryItem("Chuồng đệm", "🏠"),
            SubCategoryItem("Đệm ngủ bơ", "🛏️")
        )
    )
)

val collarCategoryGroups = listOf(
    CategoryGroup(
        title = "Dây dắt & Vòng cổ",
        items = listOf(
            SubCategoryItem("Vòng cổ dắt", "🦮")
        )
    )
)
