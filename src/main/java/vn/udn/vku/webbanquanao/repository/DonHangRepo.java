package vn.udn.vku.webbanquanao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.udn.vku.webbanquanao.model.DonHang;
import java.util.List;

public interface DonHangRepo extends JpaRepository<DonHang, Long> {
    List<DonHang> findByTaiKhoanIdOrderByNgayDatDesc(Long taiKhoanId);

    List<DonHang> findAllByOrderByNgayDatDesc();

    @Query("SELECT COALESCE(SUM(d.tongTien), 0) FROM DonHang d WHERE d.trangThai = 'DA_GIAO'")
    Double tinhTongDoanhThu();
}