package vn.udn.vku.webbanquanao.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.udn.vku.webbanquanao.model.SanPham;
import java.util.List;

public interface SanPhamRepo extends JpaRepository<SanPham, Long> {
    // Tìm kiếm sản phẩm theo tên (không phân biệt hoa thường)
    List<SanPham> findByTenSanPhamContainingIgnoreCase(String tuKhoa);

    // Lọc sản phẩm theo danh mục
    List<SanPham> findByDanhMucId(Long danhMucId);

    // Lấy tối đa 4 sản phẩm cùng danh mục (loại trừ sản phẩm đang xem)
    List<SanPham> findTop4ByDanhMucIdAndIdNot(Long danhMucId, Long id);
}