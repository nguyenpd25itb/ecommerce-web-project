package vn.udn.vku.webbanquanao.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.udn.vku.webbanquanao.model.DonHang;
import vn.udn.vku.webbanquanao.model.SanPham;
import vn.udn.vku.webbanquanao.model.TaiKhoan;
import vn.udn.vku.webbanquanao.service.DanhMucService;
import vn.udn.vku.webbanquanao.service.DonHangService;
import vn.udn.vku.webbanquanao.service.SanPhamService;

import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final SanPhamService sanPhamService;
    private final DanhMucService danhMucService;
    private final DonHangService donHangService;

    private boolean khongPhaiAdmin(HttpSession session) {
        TaiKhoan user = (TaiKhoan) session.getAttribute("USER_LOGIN");
        return user == null || !"ADMIN".equals(user.getVaiTro());
    }

    // 1. Trang tổng quan & Quản lý sản phẩm
    @GetMapping({"", "/san-pham"})
    public String quanLySanPham(HttpSession session, Model model) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";

        List<SanPham> dsSanPham = sanPhamService.layTatCaSanPham();
        List<DonHang> dsDonHang = donHangService.layTatCaDonHang();

        model.addAttribute("tongDoanhThu", donHangService.tinhTongDoanhThu());
        model.addAttribute("tongDonHang", dsDonHang.size());
        model.addAttribute("tongSanPham", dsSanPham.size());
        model.addAttribute("danhSachSanPham", dsSanPham);
        model.addAttribute("danhSachDanhMuc", danhMucService.layTatCaDanhMuc());
        return "admin/san-pham";
    }

    @PostMapping("/san-pham/them")
    public String themSanPham(
            @RequestParam("tenSanPham") String tenSanPham,
            @RequestParam("giaBan") Double giaBan,
            @RequestParam(name = "danhMucId", required = false) Long danhMucId,
            @RequestParam(name = "hinhAnh", required = false) String hinhAnh,
            @RequestParam(name = "moTa", required = false) String moTa,
            @RequestParam("mauSac") String mauSac,
            @RequestParam("kichThuoc") String kichThuoc,
            @RequestParam("soLuongTon") Integer soLuongTon,
            HttpSession session,
            RedirectAttributes ra
    ) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";

        sanPhamService.themSanPhamMoi(tenSanPham, giaBan, danhMucId, hinhAnh, moTa, mauSac, kichThuoc, soLuongTon);
        ra.addFlashAttribute("thongBao", "Đã thêm sản phẩm mới thành công!");
        return "redirect:/admin/san-pham";
    }

    @GetMapping("/san-pham/sua/{id}")
    public String formSuaSanPham(@PathVariable("id") Long id, HttpSession session, Model model) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";

        SanPham sp = sanPhamService.laySanPhamTheoId(id);
        if (sp == null) return "redirect:/admin/san-pham";

        model.addAttribute("sanPham", sp);
        model.addAttribute("danhSachDanhMuc", danhMucService.layTatCaDanhMuc());
        return "admin/sua-san-pham";
    }

    @PostMapping("/san-pham/sua/{id}")
    public String xuLySuaSanPham(
            @PathVariable("id") Long id,
            @RequestParam("tenSanPham") String tenSanPham,
            @RequestParam("giaBan") Double giaBan,
            @RequestParam(name = "danhMucId", required = false) Long danhMucId,
            @RequestParam(name = "hinhAnh", required = false) String hinhAnh,
            @RequestParam(name = "moTa", required = false) String moTa,
            HttpSession session,
            RedirectAttributes ra
    ) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";

        sanPhamService.capNhatSanPham(id, tenSanPham, giaBan, danhMucId, hinhAnh, moTa);
        ra.addFlashAttribute("thongBao", "Đã cập nhật sản phẩm #" + id + " thành công!");
        return "redirect:/admin/san-pham";
    }

    @GetMapping("/san-pham/{id}/bien-the")
    public String xemBienThe(@PathVariable("id") Long id, HttpSession session, Model model) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";

        SanPham sp = sanPhamService.laySanPhamTheoId(id);
        if (sp == null) return "redirect:/admin/san-pham";

        model.addAttribute("sanPham", sp);
        model.addAttribute("danhSachBienThe", sanPhamService.layDanhSachBienThe(id));
        return "admin/bien-the";
    }

    @PostMapping("/san-pham/{id}/bien-the/them")
    public String themBienThe(
            @PathVariable("id") Long id,
            @RequestParam("mauSac") String mauSac,
            @RequestParam("kichThuoc") String kichThuoc,
            @RequestParam("soLuongTon") Integer soLuongTon,
            HttpSession session,
            RedirectAttributes ra
    ) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";

        sanPhamService.themHoacCapNhatBienThe(id, mauSac, kichThuoc, soLuongTon);
        ra.addFlashAttribute("thongBao", "Đã cập nhật biến thể / nhập kho thành công!");
        return "redirect:/admin/san-pham/" + id + "/bien-the";
    }

    @GetMapping("/san-pham/xoa/{id}")
    public String xoaSanPham(@PathVariable("id") Long id, HttpSession session, RedirectAttributes ra) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";

        try {
            sanPhamService.xoaSanPham(id);
            ra.addFlashAttribute("thongBao", "Đã xóa sản phẩm!");
        } catch (Exception e) {
            ra.addFlashAttribute("loi", "Không thể xóa sản phẩm này vì đã phát sinh đơn hàng!");
        }
        return "redirect:/admin/san-pham";
    }

    // 2. Quản lý danh mục
    @PostMapping("/danh-muc/them")
    public String themDanhMuc(@RequestParam("tenDanhMuc") String tenDanhMuc,
                              HttpSession session, RedirectAttributes ra) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";
        danhMucService.themDanhMuc(tenDanhMuc);
        ra.addFlashAttribute("thongBao", "Đã thêm danh mục mới!");
        return "redirect:/admin/san-pham";
    }

    @GetMapping("/danh-muc/xoa/{id}")
    public String xoaDanhMuc(@PathVariable("id") Long id, HttpSession session, RedirectAttributes ra) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";
        try {
            danhMucService.xoaDanhMuc(id);
            ra.addFlashAttribute("thongBao", "Đã xóa danh mục!");
        } catch (Exception e) {
            ra.addFlashAttribute("loi", "Không thể xóa danh mục đang có sản phẩm!");
        }
        return "redirect:/admin/san-pham";
    }

    // 3. Quản lý đơn hàng
    @GetMapping("/don-hang")
    public String quanLyDonHang(HttpSession session, Model model) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";

        model.addAttribute("danhSachDonHang", donHangService.layTatCaDonHang());
        return "admin/don-hang";
    }

    @GetMapping("/don-hang/{id}")
    public String chiTietDonHang(@PathVariable("id") Long id, HttpSession session, Model model) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";

        DonHang dh = donHangService.layDonHangTheoId(id);
        if (dh == null) return "redirect:/admin/don-hang";

        model.addAttribute("donHang", dh);
        model.addAttribute("chiTietList", donHangService.layChiTietDonHang(id));
        return "admin/chi-tiet-don-hang";
    }

    @PostMapping("/don-hang/{id}/trang-thai")
    public String capNhatTrangThaiDonHang(
            @PathVariable("id") Long id,
            @RequestParam("trangThai") String trangThai,
            HttpSession session,
            RedirectAttributes ra
    ) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";

        donHangService.capNhatTrangThai(id, trangThai);
        ra.addFlashAttribute("thongBao", "Đã cập nhật trạng thái đơn hàng #" + id);
        return "redirect:/admin/don-hang";
    }

    @PostMapping("/don-hang/cap-nhat-tat-ca")
    public String capNhatTatCaTrangThai(
            @RequestParam(name = "donHangIds", required = false) List<Long> donHangIds,
            @RequestParam(name = "trangThais", required = false) List<String> trangThais,
            HttpSession session,
            RedirectAttributes ra
    ) {
        if (khongPhaiAdmin(session)) return "redirect:/dang-nhap";

        if (donHangIds != null && trangThais != null && donHangIds.size() == trangThais.size()) {
            for (int i = 0; i < donHangIds.size(); i++) {
                donHangService.capNhatTrangThai(donHangIds.get(i), trangThais.get(i));
            }
            ra.addFlashAttribute("thongBao", "Đã lưu cập nhật trạng thái cho tất cả đơn hàng!");
        }
        return "redirect:/admin/don-hang";
    }
}