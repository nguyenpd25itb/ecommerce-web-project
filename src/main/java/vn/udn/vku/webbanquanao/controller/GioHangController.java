package vn.udn.vku.webbanquanao.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import vn.udn.vku.webbanquanao.model.BienTheSanPham;
import vn.udn.vku.webbanquanao.model.ChiTietDonHang;
import vn.udn.vku.webbanquanao.model.DonHang;
import vn.udn.vku.webbanquanao.repository.BienTheSanPhamRepo;
import vn.udn.vku.webbanquanao.repository.ChiTietDonHangRepo;
import vn.udn.vku.webbanquanao.repository.DonHangRepo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Controller
@RequiredArgsConstructor
public class GioHangController {

    private final BienTheSanPhamRepo bienTheRepo;
    private final DonHangRepo donHangRepo;
    private final ChiTietDonHangRepo chiTietDonHangRepo;

    public static class CartItem {
        private Long bienTheId;
        private String tenSanPham;
        private String mauSac;
        private String kichThuoc;
        private String hinhAnh;
        private Double donGia;
        private int soLuong;

        public CartItem() {}

        public CartItem(Long bienTheId, String tenSanPham, String mauSac, String kichThuoc,
                        String hinhAnh, Double donGia, int soLuong) {
            this.bienTheId = bienTheId;
            this.tenSanPham = tenSanPham;
            this.mauSac = mauSac;
            this.kichThuoc = kichThuoc;
            this.hinhAnh = hinhAnh;
            this.donGia = donGia;
            this.soLuong = soLuong;
        }

        public Long getBienTheId() { return bienTheId; }
        public void setBienTheId(Long bienTheId) { this.bienTheId = bienTheId; }
        public String getTenSanPham() { return tenSanPham; }
        public void setTenSanPham(String tenSanPham) { this.tenSanPham = tenSanPham; }
        public String getMauSac() { return mauSac; }
        public void setMauSac(String mauSac) { this.mauSac = mauSac; }
        public String getKichThuoc() { return kichThuoc; }
        public void setKichThuoc(String kichThuoc) { this.kichThuoc = kichThuoc; }
        public String getHinhAnh() { return hinhAnh; }
        public void setHinhAnh(String hinhAnh) { this.hinhAnh = hinhAnh; }
        public Double getDonGia() { return donGia; }
        public void setDonGia(Double donGia) { this.donGia = donGia; }
        public int getSoLuong() { return soLuong; }
        public void setSoLuong(int soLuong) { this.soLuong = soLuong; }

        public Double getThanhTien() {
            if (donGia == null) return 0.0;
            return donGia * soLuong;
        }
    }

    @SuppressWarnings("unchecked")
    private List<CartItem> layGioHang(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("GIO_HANG");
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute("GIO_HANG", cart);
        }
        return cart;
    }

    private Double tinhTongTien(List<CartItem> cart) {
        double total = 0.0;
        for (CartItem item : cart) {
            total += item.getThanhTien();
        }
        return total;
    }

    @GetMapping("/gio-hang")
    public String xemGioHang(HttpSession session, Model model) {
        List<CartItem> cart = layGioHang(session);
        model.addAttribute("danhSachGioHang", cart);
        model.addAttribute("tongTien", tinhTongTien(cart));
        return "gio-hang";
    }

    @PostMapping("/gio-hang/them")
    public String themVaoGio(
            @RequestParam("bienTheId") Long bienTheId,
            @RequestParam(name = "soLuong", defaultValue = "1") int soLuong,
            HttpSession session
    ) {
        if (soLuong < 1) soLuong = 1;
        BienTheSanPham bt = bienTheRepo.findById(bienTheId).orElse(null);
        if (bt == null || bt.getSanPham() == null) {
            return "redirect:/";
        }

        int tonKho = bt.getSoLuongTon() != null ? bt.getSoLuongTon() : 0;
        if (tonKho <= 0) {
            return "redirect:/san-pham/" + bt.getSanPham().getId();
        }
        int soLuongHopLe = Math.min(soLuong, tonKho);

        List<CartItem> cart = layGioHang(session);
        boolean daCo = false;
        for (CartItem item : cart) {
            if (item.getBienTheId().equals(bienTheId)) {
                item.setSoLuong(Math.min(item.getSoLuong() + soLuongHopLe, tonKho));
                daCo = true;
                break;
            }
        }

        if (!daCo) {
            Double gia = bt.getSanPham().getGiaBan() != null ? bt.getSanPham().getGiaBan() : 0.0;
            cart.add(new CartItem(
                    bt.getId(),
                    bt.getSanPham().getTenSanPham(),
                    bt.getMauSac(),
                    bt.getKichThuoc(),
                    bt.getSanPham().getHinhAnh(),
                    gia,
                    soLuongHopLe
            ));
        }

        return "redirect:/gio-hang";
    }

    @PostMapping("/gio-hang/cap-nhat")
    public String capNhatSoLuong(
            @RequestParam("bienTheId") Long bienTheId,
            @RequestParam("soLuong") int soLuong,
            HttpSession session
    ) {
        List<CartItem> cart = layGioHang(session);
        Iterator<CartItem> it = cart.iterator();
        while (it.hasNext()) {
            CartItem item = it.next();
            if (item.getBienTheId().equals(bienTheId)) {
                if (soLuong <= 0) {
                    it.remove();
                } else {
                    BienTheSanPham bt = bienTheRepo.findById(bienTheId).orElse(null);
                    int tonKho = (bt != null && bt.getSoLuongTon() != null) ? bt.getSoLuongTon() : soLuong;
                    item.setSoLuong(Math.min(soLuong, Math.max(tonKho, 1)));
                }
                break;
            }
        }
        return "redirect:/gio-hang";
    }

    @GetMapping("/gio-hang/xoa/{bienTheId}")
    public String xoaKhoiGio(@PathVariable("bienTheId") Long bienTheId, HttpSession session) {
        List<CartItem> cart = layGioHang(session);
        cart.removeIf(item -> item.getBienTheId().equals(bienTheId));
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
        List<CartItem> cart = layGioHang(session);
        if (cart.isEmpty()) {
            return "redirect:/gio-hang";
        }

        Double tongTien = tinhTongTien(cart);

        DonHang donHang = new DonHang();
        donHang.setNgayDat(LocalDateTime.now());
        donHang.setTongTien(tongTien);
        donHang.setTrangThai("CHO_XAC_NHAN");
        donHang.setHoTenNguoiNhan(hoTenNguoiNhan);
        donHang.setSoDienThoaiGiao(soDienThoai);
        donHang.setDiaChiGiao(diaChiGiaoHang);
        donHang.setGhiChu(ghiChu);

        DonHang savedOrder = donHangRepo.save(donHang);

        for (CartItem item : cart) {
            BienTheSanPham bt = bienTheRepo.findById(item.getBienTheId()).orElse(null);
            if (bt != null) {
                int tonHienTai = bt.getSoLuongTon() != null ? bt.getSoLuongTon() : 0;
                bt.setSoLuongTon(Math.max(0, tonHienTai - item.getSoLuong()));
                bienTheRepo.save(bt);
            }

            ChiTietDonHang ct = new ChiTietDonHang();
            ct.setDonHang(savedOrder);
            ct.setBienTheSanPham(bt);
            ct.setSoLuong(item.getSoLuong());
            ct.setDonGia(item.getDonGia());
            chiTietDonHangRepo.save(ct);
        }

        session.removeAttribute("GIO_HANG");
        model.addAttribute("donHang", savedOrder);
        return "dat-hang-thanh-cong";
    }
}