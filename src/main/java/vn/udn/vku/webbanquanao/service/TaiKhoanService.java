package vn.udn.vku.webbanquanao.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.udn.vku.webbanquanao.model.TaiKhoan;
import vn.udn.vku.webbanquanao.repository.TaiKhoanRepo;

@Service
@RequiredArgsConstructor
public class TaiKhoanService {

    private final TaiKhoanRepo taiKhoanRepo;

    public TaiKhoan dangNhap(String tenDangNhap, String matKhau) {
        if (tenDangNhap == null || matKhau == null) return null;
        TaiKhoan tk = taiKhoanRepo.findByTenDangNhap(tenDangNhap.trim());
        if (tk != null && tk.getMatKhau().equals(matKhau)) {
            return tk;
        }
        return null;
    }

    /**
     * Đăng ký tài khoản mới cho khách hàng.
     * @return null nếu thành công, hoặc chuỗi thông báo lỗi nếu thất bại.
     */
    public String dangKy(TaiKhoan taiKhoanMoi, String xacNhanMatKhau) {
        if (taiKhoanMoi.getTenDangNhap() == null || taiKhoanMoi.getTenDangNhap().trim().isEmpty()) {
            return "Tên đăng nhập không được để trống!";
        }
        String username = taiKhoanMoi.getTenDangNhap().trim();
        if (taiKhoanRepo.findByTenDangNhap(username) != null) {
            return "Tên đăng nhập đã tồn tại, vui lòng chọn tên khác!";
        }
        if (taiKhoanMoi.getMatKhau() == null || taiKhoanMoi.getMatKhau().length() < 4) {
            return "Mật khẩu phải có ít nhất 4 ký tự!";
        }
        if (!taiKhoanMoi.getMatKhau().equals(xacNhanMatKhau)) {
            return "Mật khẩu xác nhận không khớp!";
        }

        taiKhoanMoi.setTenDangNhap(username);
        taiKhoanMoi.setVaiTro("KHACH_HANG");
        taiKhoanRepo.save(taiKhoanMoi);
        return null;
    }
}