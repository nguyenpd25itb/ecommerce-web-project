package vn.udn.vku.webbanquanao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.udn.vku.webbanquanao.model.BienTheSanPham;

import java.util.List;

public interface BienTheSanPhamRepo extends JpaRepository<BienTheSanPham, Long> {
    List<BienTheSanPham> findBySanPhamId(Long sanPhamId);
}