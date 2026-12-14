package vn.udn.vku.webbanquanao.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.udn.vku.webbanquanao.dto.CartItem;
import vn.udn.vku.webbanquanao.model.BienTheSanPham;
import vn.udn.vku.webbanquanao.model.ChiTietDonHang;
import vn.udn.vku.webbanquanao.model.DonHang;
import vn.udn.vku.webbanquanao.model.TaiKhoan;
import vn.udn.vku.webbanquanao.repository.BienTheSanPhamRepo;
import vn.udn.vku.webbanquanao.repository.ChiTietDonHangRepo;
import vn.udn.vku.webbanquanao.repository.DonHangRepo;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DonHangService {

    private final DonHangRepo donHangRepo;
    private final ChiTietDonHangRepo chiTietDonHangRepo;
    private final BienTheSanPhamRepo bienTheRepo;
    private final GioHangService gioHangService;

    @Transactional
    public DonHang datHang(String hoTenNguoiNhan, String soDienThoai,
                           String diaChiGiaoHang, String ghiChu, HttpSession session) {
        List<CartItem> cart = gioHangService.layGioHang(session);
        if (cart.isEmpty()) {
            return null;
        }

        Double tongTien = gioHangService.tinhTongTien(cart);
        TaiKhoan nguoiDungHienTai = (TaiKhoan) session.getAttribute("USER_LOGIN");

        DonHang donHang = new DonHang();
        donHang.setNgayDat(LocalDateTime.now());
        donHang.setTongTien(tongTien);
        donHang.setTrangThai("CHO_XAC_NHAN");
        donHang.setHoTenNguoiNhan(hoTenNguoiNhan);
        donHang.setSoDienThoaiGiao(soDienThoai);
        donHang.setDiaChiGiao(diaChiGiaoHang);
        donHang.setGhiChu(ghiChu);
        donHang.setTaiKhoan(nguoiDungHienTai);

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

        gioHangService.xoaToanBoGio(session);
        return savedOrder;
    }

    public List<DonHang> layTatCaDonHang() {
        return donHangRepo.findAllByOrderByNgayDatDesc();
    }

    public DonHang layDonHangTheoId(Long id) {
        return donHangRepo.findById(id).orElse(null);
    }

    public List<ChiTietDonHang> layChiTietDonHang(Long donHangId) {
        return chiTietDonHangRepo.findByDonHangId(donHangId);
    }

    public Double tinhTongDoanhThu() {
        return donHangRepo.tinhTongDoanhThu();
    }

    @Transactional
    public void capNhatTrangThai(Long donHangId, String trangThaiMoi) {
        DonHang dh = donHangRepo.findById(donHangId).orElse(null);
        if (dh == null) return;

        String trangThaiCu = dh.getTrangThai();
        // Nếu chuyển sang DA_HUY (mà trước đó chưa hủy) thì hoàn lại số lượng tồn kho
        if ("DA_HUY".equals(trangThaiMoi) && !"DA_HUY".equals(trangThaiCu)) {
            List<ChiTietDonHang> chiTietList = chiTietDonHangRepo.findByDonHangId(donHangId);
            for (ChiTietDonHang ct : chiTietList) {
                BienTheSanPham bt = ct.getBienTheSanPham();
                if (bt != null && ct.getSoLuong() != null) {
                    int tonHienTai = bt.getSoLuongTon() != null ? bt.getSoLuongTon() : 0;
                    bt.setSoLuongTon(tonHienTai + ct.getSoLuong());
                    bienTheRepo.save(bt);
                }
            }
        }

        dh.setTrangThai(trangThaiMoi);
        donHangRepo.save(dh);
    }

    // Lấy danh sách đơn hàng của riêng 1 tài khoản khách hàng
    public List<DonHang> layDonHangCuaTaiKhoan(Long taiKhoanId) {
        return donHangRepo.findByTaiKhoanIdOrderByNgayDatDesc(taiKhoanId);
    }

    // Khách hàng tự hủy đơn (chỉ cho hủy đơn của chính mình và đang CHO_XAC_NHAN)
    @Transactional
    public boolean khachHuyDonHang(Long donHangId, Long taiKhoanId) {
        DonHang dh = donHangRepo.findById(donHangId).orElse(null);
        if (dh == null || dh.getTaiKhoan() == null || !dh.getTaiKhoan().getId().equals(taiKhoanId)) {
            return false;
        }
        if (!"CHO_XAC_NHAN".equals(dh.getTrangThai())) {
            return false;
        }
        capNhatTrangThai(donHangId, "DA_HUY");
        return true;
    }
}