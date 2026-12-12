package vn.udn.vku.webbanquanao.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import vn.udn.vku.webbanquanao.model.BienTheSanPham;
import vn.udn.vku.webbanquanao.model.SanPham;
import vn.udn.vku.webbanquanao.repository.BienTheSanPhamRepo;
import vn.udn.vku.webbanquanao.repository.SanPhamRepo;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class SanPhamController {

    private final SanPhamRepo sanPhamRepo;
    private final BienTheSanPhamRepo bienTheRepo;

    @GetMapping("/san-pham/{id}")
    public String chiTietSanPham(@PathVariable("id") Long id, Model model) {
        SanPham sanPham = sanPhamRepo.findById(id).orElse(null);
        if (sanPham == null) {
            return "redirect:/";
        }

        List<BienTheSanPham> danhSachBienThe = bienTheRepo.findAll().stream()
                .filter(bt -> bt.getSanPham() != null && bt.getSanPham().getId().equals(id))
                .toList();

        model.addAttribute("sanPham", sanPham);
        model.addAttribute("danhSachBienThe", danhSachBienThe);
        return "chi-tiet-san-pham";
    }
}