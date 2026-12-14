package vn.udn.vku.webbanquanao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.udn.vku.webbanquanao.model.ChiTietDonHang;
import java.util.List;

public interface ChiTietDonHangRepo extends JpaRepository<ChiTietDonHang, Long> {
    List<ChiTietDonHang> findByDonHangId(Long donHangId);
}