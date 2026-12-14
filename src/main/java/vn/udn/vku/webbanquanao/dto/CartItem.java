package vn.udn.vku.webbanquanao.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private Long bienTheId;
    private String tenSanPham;
    private String mauSac;
    private String kichThuoc;
    private String hinhAnh;
    private Double donGia;
    private int soLuong;

    public Double getThanhTien() {
        if (donGia == null) return 0.0;
        return donGia * soLuong;
    }
}