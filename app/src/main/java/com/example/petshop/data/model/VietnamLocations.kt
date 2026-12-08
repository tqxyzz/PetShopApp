package com.example.petshop.data.model

data class WardModel(
    val code: String,
    val name: String
)

data class ProvinceModel(
    val code: String,
    val name: String,
    val wards: List<WardModel>
)

object VietnamLocationsData {
    fun normalize(input: String): String {
        val temp = java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFD)
        val pattern = java.util.regex.Pattern.compile("\\p{InCombiningDiacriticalMarks}+")
        return pattern.matcher(temp).replaceAll("").lowercase().trim()
    }

    val provinces = listOf(
        ProvinceModel(
            code = "SG",
            name = "TP. Hồ Chí Minh",
            wards = listOf(
                WardModel("bn", "Phường Bến Nghé"),
                WardModel("bt", "Phường Bến Thành"),
                WardModel("dk", "Phường Đa Kao"),
                WardModel("tp", "Phường Tân Phong"),
                WardModel("td", "Phường Tân Phú"),
                WardModel("tds", "Phường Thảo Điền"),
                WardModel("an", "Phường An Phú"),
                WardModel("pmh", "Phường Phú Mỹ Hưng"),
                WardModel("qt", "Phường Tân Hưng"),
                WardModel("bc", "Xã Bình Chánh")
            )
        ),
        ProvinceModel(
            code = "HN",
            name = "Hà Nội",
            wards = listOf(
                WardModel("hb", "Phường Hàng Bạc"),
                WardModel("tt", "Phường Tràng Tiền"),
                WardModel("ph", "Phường Phố Huế"),
                WardModel("cv", "Phường Cống Vị"),
                WardModel("yh", "Phường Yên Hòa"),
                WardModel("md", "Phường Mỹ Đình 1"),
                WardModel("cg", "Phường Dịch Vọng"),
                WardModel("hd", "Phường Văn Quán"),
                WardModel("lk", "Xã La Khê"),
                WardModel("dd", "Phường Ô Chợ Dừa")
            )
        ),
        ProvinceModel(
            code = "DN",
            name = "Đà Nẵng",
            wards = listOf(
                WardModel("hc", "Phường Hải Châu 1"),
                WardModel("th", "Phường Thạch Thang"),
                WardModel("pc", "Phường Phước Mỹ"),
                WardModel("anv", "Phường An Hải Bắc"),
                WardModel("mk", "Phường Mỹ An"),
                WardModel("mh", "Phường Mân Thái"),
                WardModel("hk", "Phường Hòa Khế"),
                WardModel("hc3", "Phường Hòa Cường Bắc")
            )
        ),
        ProvinceModel(
            code = "HP",
            name = "Hải Phòng",
            wards = listOf(
                WardModel("hb", "Phường Hoàng Văn Thụ"),
                WardModel("mh", "Phường Minh Khai"),
                WardModel("tg", "Phường Trại Gác"),
                WardModel("dc", "Phường Dư Hàng Kênh"),
                WardModel("kdu", "Phường Kênh Dương")
            )
        ),
        ProvinceModel(
            code = "CT",
            name = "Cần Thơ",
            wards = listOf(
                WardModel("ta", "Phường Tân An"),
                WardModel("ai", "Phường An Hội"),
                WardModel("ac", "Phường An Cư"),
                WardModel("xl", "Phường Xuân Khánh"),
                WardModel("hth", "Phường Hưng Lợi")
            )
        ),
        ProvinceModel(
            code = "BD",
            name = "Bình Dương",
            wards = listOf(
                WardModel("ph", "Phường Phú Hòa"),
                WardModel("pl", "Phường Phú Lợi"),
                WardModel("dt", "Phường Dĩ An"),
                WardModel("la", "Phường Lái Thiêu"),
                WardModel("th", "Phường Thuận Giao")
            )
        ),
        ProvinceModel(
            code = "DN2",
            name = "Đồng Nai",
            wards = listOf(
                WardModel("qb", "Phường Quyết Thắng"),
                WardModel("thb", "Phường Thống Nhất"),
                WardModel("bh", "Phường Bửu Long"),
                WardModel("anb", "Phường An Bình"),
                WardModel("l_an", "Xã Long An")
            )
        ),
        ProvinceModel(
            code = "KH",
            name = "Khánh Hòa",
            wards = listOf(
                WardModel("lth", "Phường Lộc Thọ"),
                WardModel("v_tho", "Phường Vạn Thọ"),
                WardModel("v_hai", "Phường Vĩnh Hải"),
                WardModel("p_son", "Phường Phước Long")
            )
        ),
        ProvinceModel(
            code = "LD",
            name = "Lâm Đồng",
            wards = listOf(
                WardModel("p1", "Phường 1, Đà Lạt"),
                WardModel("p2", "Phường 2, Đà Lạt"),
                WardModel("p3", "Phường 3, Đà Lạt"),
                WardModel("tt_loc", "Phường Lộc Sơn, Bảo Lộc")
            )
        ),
        ProvinceModel(
            code = "TTH",
            name = "Thừa Thiên Huế",
            wards = listOf(
                WardModel("v_vinh", "Phường Vĩnh Ninh"),
                WardModel("p_duc", "Phường Phước Vĩnh"),
                WardModel("x_phu", "Phường Phú Nhuận"),
                WardModel("t_loc", "Phường Trường An")
            )
        ),
        ProvinceModel(
            code = "QN",
            name = "Quảng Ninh",
            wards = listOf(
                WardModel("bh", "Phường Bạch Đằng"),
                WardModel("h_ga", "Phường Hồng Gai"),
                WardModel("b_ch", "Phường Bãi Cháy"),
                WardModel("t_ha", "Phường Tuần Châu")
            )
        ),
        ProvinceModel(
            code = "BN",
            name = "Bắc Ninh",
            wards = listOf(
                WardModel("s_hoa", "Phường Suối Hoa"),
                WardModel("n_xinh", "Phường Ninh Xá"),
                WardModel("v_ap", "Phường Vệ An"),
                WardModel("k_bac", "Phường Kinh Bắc")
            )
        ),
        ProvinceModel(
            code = "NA",
            name = "Nghệ An",
            wards = listOf(
                WardModel("h_v", "Phường Hưng Vĩnh"),
                WardModel("h_phuc", "Phường Hưng Phúc"),
                WardModel("q_tr", "Phường Quang Trung"),
                WardModel("l_vi", "Phường Lê Lợi")
            )
        ),
        ProvinceModel(
            code = "HD",
            name = "Hải Dương",
            wards = listOf(
                WardModel("n_quyen", "Phường Nguyễn Trãi"),
                WardModel("tr_phu", "Phường Trần Phú"),
                WardModel("l_thanh", "Phường Lê Thanh Nghị")
            )
        ),
        ProvinceModel(
            code = "TH",
            name = "Thanh Hóa",
            wards = listOf(
                WardModel("d_dien", "Phường Điện Biên"),
                WardModel("l_tho", "Phường Lam Sơn"),
                WardModel("b_son", "Phường Ba Đình")
            )
        ),
        ProvinceModel(
            code = "QN2",
            name = "Quảng Nam",
            wards = listOf(
                WardModel("m_an", "Phường Minh An, Hội An"),
                WardModel("s_phong", "Phường Sơn Phong, Hội An"),
                WardModel("t_an", "Phường Tân An, Hội An")
            )
        ),
        ProvinceModel(
            code = "VP",
            name = "Vĩnh Phúc",
            wards = listOf(
                WardModel("l_hong", "Phường Liên Bảo"),
                WardModel("t_tich", "Phường Tích Sơn"),
                WardModel("h_van", "Phường Hội Hợp")
            )
        ),
        ProvinceModel(
            code = "TN",
            name = "Thái Nguyên",
            wards = listOf(
                WardModel("tr_thi", "Phường Trưng Vương"),
                WardModel("p_duc", "Phường Phan Đình Phùng"),
                WardModel("q_tr", "Phường Quang Trung")
            )
        ),
        ProvinceModel(
            code = "ND",
            name = "Nam Định",
            wards = listOf(
                WardModel("v_cu", "Phường Vị Xuyên"),
                WardModel("tr_v", "Phường Trần Vị"),
                WardModel("n_du", "Phường Năng Tĩnh")
            )
        ),
        ProvinceModel(
            code = "KG",
            name = "Kiên Giang",
            wards = listOf(
                WardModel("v_th", "Phường Vĩnh Thanh Vân"),
                WardModel("v_hiep", "Phường Vĩnh Hiệp"),
                WardModel("a_hoa", "Phường An Hòa")
            )
        ),
        ProvinceModel(
            code = "DL",
            name = "Đắk Lắk",
            wards = listOf(
                WardModel("t_an", "Phường Tân Lợi"),
                WardModel("t_lap", "Phường Tân Lập"),
                WardModel("e_tam", "Phường Ea Tam")
            )
        ),
        ProvinceModel(
            code = "CM",
            name = "Cà Mau",
            wards = listOf(
                WardModel("p1", "Phường 1, Cà Mau"),
                WardModel("p5", "Phường 5, Cà Mau"),
                WardModel("t_binh", "Phường Tân Xuyên")
            )
        ),
        ProvinceModel(
            code = "BD2",
            name = "Bình Định",
            wards = listOf(
                WardModel("l_mai", "Phường Lê Hồng Phong"),
                WardModel("tr_phu", "Phường Trần Phú"),
                WardModel("n_van", "Phường Ngô Mây")
            )
        ),
        ProvinceModel(
            code = "QNG",
            name = "Quảng Ngãi",
            wards = listOf(
                WardModel("l_hong", "Phường Lê Hồng Phong"),
                WardModel("tr_nghia", "Phường Trần Hưng Đạo"),
                WardModel("ng_phu", "Phường Nghĩa Chánh")
            )
        ),
        ProvinceModel(
            code = "BTR",
            name = "Bến Tre",
            wards = listOf(
                WardModel("p1", "Phường 1, Bến Tre"),
                WardModel("p3", "Phường 3, Bến Tre"),
                WardModel("p_phu", "Phường Phú Khương")
            )
        ),
        ProvinceModel(
            code = "TG",
            name = "Tiền Giang",
            wards = listOf(
                WardModel("p1", "Phường 1, Mỹ Tho"),
                WardModel("p4", "Phường 4, Mỹ Tho"),
                WardModel("d_dao", "Phường Đạo Thạnh")
            )
        ),
        ProvinceModel(
            code = "AG",
            name = "An Giang",
            wards = listOf(
                WardModel("m_binh", "Phường Mỹ Bình"),
                WardModel("m_long", "Phường Mỹ Long"),
                WardModel("m_xuyen", "Phường Mỹ Xuyên")
            )
        ),
        ProvinceModel(
            code = "DT",
            name = "Đồng Tháp",
            wards = listOf(
                WardModel("p1", "Phường 1, Cao Lãnh"),
                WardModel("p2", "Phường 2, Cao Lãnh"),
                WardModel("h_an", "Phường Hòa An")
            )
        ),
        ProvinceModel(
            code = "VL",
            name = "Vĩnh Long",
            wards = listOf(
                WardModel("p1", "Phường 1, Vĩnh Long"),
                WardModel("p3", "Phường 3, Vĩnh Long"),
                WardModel("t_hoa", "Phường Trường An")
            )
        ),
        ProvinceModel(
            code = "TV",
            name = "Trà Vinh",
            wards = listOf(
                WardModel("p1", "Phường 1, Trà Vinh"),
                WardModel("p3", "Phường 3, Trà Vinh"),
                WardModel("p6", "Phường 6, Trà Vinh")
            )
        ),
        ProvinceModel(
            code = "ST",
            name = "Sóc Trăng",
            wards = listOf(
                WardModel("p1", "Phường 1, Sóc Trăng"),
                WardModel("p2", "Phường 2, Sóc Trăng"),
                WardModel("p6", "Phường 6, Sóc Trăng")
            )
        ),
        ProvinceModel(
            code = "BL",
            name = "Bạc Liêu",
            wards = listOf(
                WardModel("p1", "Phường 1, Bạc Liêu"),
                WardModel("p3", "Phường 3, Bạc Liêu"),
                WardModel("p5", "Phường 5, Bạc Liêu")
            )
        ),
        ProvinceModel(
            code = "HG",
            name = "Hậu Giang",
            wards = listOf(
                WardModel("p1", "Phường 1, Vị Thanh"),
                WardModel("p3", "Phường 3, Vị Thanh"),
                WardModel("p_thd", "Phường Lái Hiếu")
            )
        )
    )
}
