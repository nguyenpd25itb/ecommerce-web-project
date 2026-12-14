package vn.udn.vku.webbanquanao;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import vn.udn.vku.webbanquanao.model.*;
import vn.udn.vku.webbanquanao.repository.*;

@Component
@RequiredArgsConstructor
public class KhoiTaoDuLieu implements CommandLineRunner {

    private final TaiKhoanRepo taiKhoanRepo;
    private final DanhMucRepo danhMucRepo;
    private final SanPhamRepo sanPhamRepo;
    private final BienTheSanPhamRepo bienTheRepo;

    @Override
    public void run(String... args) {
        if (taiKhoanRepo.count() == 0) {
            TaiKhoan admin = new TaiKhoan();
            admin.setTenDangNhap("admin");
            admin.setMatKhau("123456");
            admin.setHoTen("Quản Trị Viên");
            admin.setEmail("admin@vku.udn.vn");
            admin.setVaiTro("ADMIN");
            taiKhoanRepo.save(admin);

            TaiKhoan khach = new TaiKhoan();
            khach.setTenDangNhap("khach");
            khach.setMatKhau("123456");
            khach.setHoTen("Phạm Đình Nguyên");
            khach.setSoDienThoai("0898429525");
            khach.setDiaChi("470 Trần Đại Nghĩa, Ngũ Hành Sơn, Đà Nẵng");
            khach.setVaiTro("KHACH_HANG");
            taiKhoanRepo.save(khach);

            DanhMuc aoThun = new DanhMuc();
            aoThun.setTenDanhMuc("Áo Thun");
            danhMucRepo.save(aoThun);

            DanhMuc quanJean = new DanhMuc();
            quanJean.setTenDanhMuc("Quần Jean");
            danhMucRepo.save(quanJean);

            SanPham sp1 = new SanPham();
            sp1.setTenSanPham("Áo Thun Cotton Basic VKU");
            sp1.setGiaBan(199000.0);
            sp1.setMoTa("Chất liệu 100% cotton thoáng mát, form rộng trẻ trung.");
            sp1.setHinhAnh("https://images.unsplash.com/photo-1521572163474-6864f9cf17ab?w=500");
            sp1.setDanhMuc(aoThun);
            sanPhamRepo.save(sp1);

            BienTheSanPham bt1 = new BienTheSanPham();
            bt1.setSanPham(sp1);
            bt1.setKichThuoc("L");
            bt1.setMauSac("Trắng");
            bt1.setSoLuongTon(20);
            bienTheRepo.save(bt1);

            BienTheSanPham bt2 = new BienTheSanPham();
            bt2.setSanPham(sp1);
            bt2.setKichThuoc("M");
            bt2.setMauSac("Đen");
            bt2.setSoLuongTon(15);
            bienTheRepo.save(bt2);

            SanPham sp2 = new SanPham();
            sp2.setTenSanPham("Quần Jean Slimfit Xanh Đậm");
            sp2.setGiaBan(350000.0);
            sp2.setMoTa("Vải denim co giãn nhẹ, tôn dáng, bền màu.");
            sp2.setHinhAnh("https://images.unsplash.com/photo-1542272604-787c3835535d?w=500");
            sp2.setDanhMuc(quanJean);
            sanPhamRepo.save(sp2);

            BienTheSanPham bt3 = new BienTheSanPham();
            bt3.setSanPham(sp2);
            bt3.setKichThuoc("30");
            bt3.setMauSac("Xanh Đậm");
            bt3.setSoLuongTon(10);
            bienTheRepo.save(bt3);
        }

        // Bổ sung thêm danh mục Giày Dép và Phụ Kiện nếu chưa tồn tại
        themDanhMucNeuChuaCo("Giày Dép");
        themDanhMucNeuChuaCo("Phụ Kiện");
    }

    private void themDanhMucNeuChuaCo(String tenDanhMuc) {
        boolean daCo = danhMucRepo.findAll().stream()
                .anyMatch(dm -> dm.getTenDanhMuc() != null && dm.getTenDanhMuc().equalsIgnoreCase(tenDanhMuc));
        if (!daCo) {
            DanhMuc dm = new DanhMuc();
            dm.setTenDanhMuc(tenDanhMuc);
            danhMucRepo.save(dm);
        }
    }
}