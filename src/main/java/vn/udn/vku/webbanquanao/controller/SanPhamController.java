package vn.udn.vku.webbanquanao.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import vn.udn.vku.webbanquanao.model.SanPham;
import vn.udn.vku.webbanquanao.service.SanPhamService;

@Controller
@RequiredArgsConstructor
public class SanPhamController {

    private final SanPhamService sanPhamService;

    @GetMapping("/san-pham/{id}")
    public String chiTietSanPham(@PathVariable("id") Long id, Model model) {
        SanPham sanPham = sanPhamService.laySanPhamTheoId(id);
        if (sanPham == null) {
            return "redirect:/";
        }

        model.addAttribute("sanPham", sanPham);
        model.addAttribute("danhSachBienThe", sanPhamService.layDanhSachBienThe(id));
        model.addAttribute("sanPhamLienQuan", sanPhamService.laySanPhamLienQuan(sanPham));
        return "chi-tiet-san-pham";
    }
}