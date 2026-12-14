package vn.udn.vku.webbanquanao.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.udn.vku.webbanquanao.service.DanhMucService;
import vn.udn.vku.webbanquanao.service.SanPhamService;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final SanPhamService sanPhamService;
    private final DanhMucService danhMucService;

    @GetMapping("/")
    public String trangChu(
            @RequestParam(name = "danhMucId", required = false) Long danhMucId,
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model
    ) {
        model.addAttribute("danhSachDanhMuc", danhMucService.layTatCaDanhMuc());
        model.addAttribute("danhSachSanPham", sanPhamService.timKiemVaLocSanPham(danhMucId, keyword));
        model.addAttribute("selectedDanhMucId", danhMucId);
        model.addAttribute("keyword", keyword);
        return "index";
    }
}