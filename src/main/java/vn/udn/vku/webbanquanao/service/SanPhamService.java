package vn.udn.vku.webbanquanao.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.udn.vku.webbanquanao.model.BienTheSanPham;
import vn.udn.vku.webbanquanao.model.DanhMuc;
import vn.udn.vku.webbanquanao.model.SanPham;
import vn.udn.vku.webbanquanao.repository.BienTheSanPhamRepo;
import vn.udn.vku.webbanquanao.repository.DanhMucRepo;
import vn.udn.vku.webbanquanao.repository.SanPhamRepo;

import java.util.Collections;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SanPhamService {

    private final SanPhamRepo sanPhamRepo;
    private final DanhMucRepo danhMucRepo;
    private final BienTheSanPhamRepo bienTheRepo;

    public List<SanPham> timKiemVaLocSanPham(Long danhMucId, String tuKhoa) {
        List<SanPham> danhSach = sanPhamRepo.findAll();

        return danhSach.stream()
                .filter(sp -> {
                    if (danhMucId == null) return true;
                    return sp.getDanhMuc() != null && danhMucId.equals(sp.getDanhMuc().getId());
                })
                .filter(sp -> {
                    if (tuKhoa == null || tuKhoa.trim().isEmpty()) return true;
                    String kw = tuKhoa.trim().toLowerCase();
                    String ten = sp.getTenSanPham() != null ? sp.getTenSanPham().toLowerCase() : "";
                    String moTa = sp.getMoTa() != null ? sp.getMoTa().toLowerCase() : "";
                    return ten.contains(kw) || moTa.contains(kw);
                })
                .toList();
    }

    public List<SanPham> layTatCaSanPham() {
        return sanPhamRepo.findAll();
    }

    public SanPham laySanPhamTheoId(Long id) {
        return sanPhamRepo.findById(id).orElse(null);
    }

    public List<BienTheSanPham> layDanhSachBienThe(Long sanPhamId) {
        return bienTheRepo.findBySanPhamId(sanPhamId);
    }

    public List<SanPham> laySanPhamLienQuan(SanPham sanPham) {
        if (sanPham == null || sanPham.getDanhMuc() == null) {
            return Collections.emptyList();
        }
        return sanPhamRepo.findTop4ByDanhMucIdAndIdNot(
                sanPham.getDanhMuc().getId(),
                sanPham.getId()
        );
    }

    @Transactional
    public void themSanPhamMoi(String tenSanPham, Double giaBan, Long danhMucId,
                               String hinhAnh, String moTa, String mauSac,
                               String kichThuoc, Integer soLuongTon) {
        DanhMuc dm = danhMucId != null ? danhMucRepo.findById(danhMucId).orElse(null) : null;

        SanPham sp = new SanPham();
        sp.setTenSanPham(tenSanPham);
        sp.setGiaBan(giaBan);
        sp.setDanhMuc(dm);
        sp.setHinhAnh(hinhAnh);
        sp.setMoTa(moTa);
        sanPhamRepo.save(sp);

        BienTheSanPham bt = new BienTheSanPham();
        bt.setSanPham(sp);
        bt.setMauSac(mauSac);
        bt.setKichThuoc(kichThuoc);
        bt.setSoLuongTon(soLuongTon != null ? soLuongTon : 0);
        bienTheRepo.save(bt);
    }

    @Transactional
    public void capNhatSanPham(Long id, String tenSanPham, Double giaBan, Long danhMucId,
                               String hinhAnh, String moTa) {
        SanPham sp = sanPhamRepo.findById(id).orElse(null);
        if (sp == null) return;

        DanhMuc dm = danhMucId != null ? danhMucRepo.findById(danhMucId).orElse(null) : null;
        sp.setTenSanPham(tenSanPham);
        sp.setGiaBan(giaBan);
        sp.setDanhMuc(dm);
        sp.setHinhAnh(hinhAnh);
        sp.setMoTa(moTa);
        sanPhamRepo.save(sp);
    }

    @Transactional
    public void themHoacCapNhatBienThe(Long sanPhamId, String mauSac, String kichThuoc, Integer soLuongTon) {
        SanPham sp = sanPhamRepo.findById(sanPhamId).orElse(null);
        if (sp == null) return;

        int themSoLuong = soLuongTon != null ? soLuongTon : 0;

        BienTheSanPham tonTai = bienTheRepo.findBySanPhamId(sanPhamId).stream()
                .filter(v -> v.getMauSac() != null && v.getMauSac().equalsIgnoreCase(mauSac.trim())
                        && v.getKichThuoc() != null && v.getKichThuoc().equalsIgnoreCase(kichThuoc.trim()))
                .findFirst()
                .orElse(null);

        if (tonTai != null) {
            int hienTai = tonTai.getSoLuongTon() != null ? tonTai.getSoLuongTon() : 0;
            tonTai.setSoLuongTon(Math.max(0, hienTai + themSoLuong));
            bienTheRepo.save(tonTai);
        } else {
            BienTheSanPham bt = new BienTheSanPham();
            bt.setSanPham(sp);
            bt.setMauSac(mauSac.trim());
            bt.setKichThuoc(kichThuoc.trim());
            bt.setSoLuongTon(Math.max(0, themSoLuong));
            bienTheRepo.save(bt);
        }
    }

    @Transactional
    public void xoaSanPham(Long id) {
        bienTheRepo.deleteAll(bienTheRepo.findBySanPhamId(id));
        sanPhamRepo.deleteById(id);
    }
}