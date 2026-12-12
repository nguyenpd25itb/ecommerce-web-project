package vn.udn.vku.webbanquanao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.udn.vku.webbanquanao.model.TaiKhoan;

public interface TaiKhoanRepo extends JpaRepository<TaiKhoan, Long> {
    // Tìm tài khoản theo tên đăng nhập để kiểm tra đăng nhập
    TaiKhoan findByTenDangNhap(String tenDangNhap);
}