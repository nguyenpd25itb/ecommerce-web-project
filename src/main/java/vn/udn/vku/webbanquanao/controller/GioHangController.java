package vn.udn.vku.webbanquanao.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.udn.vku.webbanquanao.dto.CartItem;
import vn.udn.vku.webbanquanao.model.ChiTietDonHang;
import vn.udn.vku.webbanquanao.model.DonHang;
import vn.udn.vku.webbanquanao.model.TaiKhoan;
import vn.udn.vku.webbanquanao.service.DonHangService;
import vn.udn.vku.webbanquanao.service.GioHangService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
            @RequestParam(name = "action", defaultValue = "cart") String action,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {
        String ketQua = gioHangService.themVaoGio(bienTheId, soLuong, session);

        if ("buy_now".equals(action)) {
            return "redirect:/gio-hang";
        }

        redirectAttributes.addFlashAttribute("thongBaoGioHang", "Đã thêm sản phẩm vào giỏ hàng!");
        return ketQua;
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

    // Xem danh sách đơn hàng của khách đang đăng nhập
    @GetMapping("/don-hang-cua-toi")
    public String donHangCuaToi(HttpSession session, Model model) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("USER_LOGIN");
        if (user == null) {
            return "redirect:/dang-nhap";
        }

        List<DonHang> danhSachDonHang = donHangService.layDonHangCuaTaiKhoan(user.getId());
        Map<Long, List<ChiTietDonHang>> mapChiTiet = new HashMap<>();
        for (DonHang dh : danhSachDonHang) {
            mapChiTiet.put(dh.getId(), donHangService.layChiTietDonHang(dh.getId()));
        }

        model.addAttribute("danhSachDonHang", danhSachDonHang);
        model.addAttribute("mapChiTiet", mapChiTiet);
        return "don-hang-cua-toi";
    }

    // Khách hàng tự hủy đơn khi đang chờ xác nhận
    @PostMapping("/don-hang-cua-toi/huy/{id}")
    public String huyDonHang(@PathVariable("id") Long id,
                             HttpSession session,
                             RedirectAttributes redirectAttributes) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("USER_LOGIN");
        if (user == null) {
            return "redirect:/dang-nhap";
        }

        boolean thanhCong = donHangService.khachHuyDonHang(id, user.getId());
        if (thanhCong) {
            redirectAttributes.addFlashAttribute("thongBao", "Đã hủy đơn hàng #" + id + " thành công!");
        } else {
            redirectAttributes.addFlashAttribute("loi", "Không thể hủy đơn hàng này (đơn đã được xác nhận hoặc không tồn tại).");
        }
        return "redirect:/don-hang-cua-toi";
    }
}