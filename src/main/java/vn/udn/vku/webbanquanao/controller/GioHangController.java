package vn.udn.vku.webbanquanao.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.udn.vku.webbanquanao.dto.CartItem;
import vn.udn.vku.webbanquanao.model.DonHang;
import vn.udn.vku.webbanquanao.service.DonHangService;
import vn.udn.vku.webbanquanao.service.GioHangService;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class GioHangController {

    private final GioHangService gioHangService;
    private final DonHangService donHangService;

    @GetMapping("/gio-hang")
    public String xemGioHang(HttpSession session, Model model) {
        List<CartItem> cart = gioHangService.layGioHang(session);
        model.addAttribute("danhSachGioHang", cart);
        model.addAttribute("tongTien", gioHangService.tinhTongTien(cart));
        return "gio-hang";
    }

    @PostMapping("/gio-hang/them")
    public String themVaoGio(
            @RequestParam("bienTheId") Long bienTheId,
            @RequestParam(name = "soLuong", defaultValue = "1") int soLuong,
            HttpSession session
    ) {
        return gioHangService.themVaoGio(bienTheId, soLuong, session);
    }

    @PostMapping("/gio-hang/cap-nhat")
    public String capNhatSoLuong(
            @RequestParam("bienTheId") Long bienTheId,
            @RequestParam("soLuong") int soLuong,
            HttpSession session
    ) {
        gioHangService.capNhatSoLuong(bienTheId, soLuong, session);
        return "redirect:/gio-hang";
    }

    @GetMapping("/gio-hang/xoa/{bienTheId}")
    public String xoaKhoiGio(@PathVariable("bienTheId") Long bienTheId, HttpSession session) {
        gioHangService.xoaKhoiGio(bienTheId, session);
        return "redirect:/gio-hang";
    }

    @PostMapping("/dat-hang")
    public String datHang(
            @RequestParam("hoTenNguoiNhan") String hoTenNguoiNhan,
            @RequestParam("soDienThoai") String soDienThoai,
            @RequestParam("diaChiGiaoHang") String diaChiGiaoHang,
            @RequestParam(name = "ghiChu", required = false) String ghiChu,
            HttpSession session,
            Model model
    ) {
        DonHang savedOrder = donHangService.datHang(
                hoTenNguoiNhan, soDienThoai, diaChiGiaoHang, ghiChu, session
        );
        if (savedOrder == null) {
            return "redirect:/gio-hang";
        }

        model.addAttribute("donHang", savedOrder);
        return "dat-hang-thanh-cong";
    }
}