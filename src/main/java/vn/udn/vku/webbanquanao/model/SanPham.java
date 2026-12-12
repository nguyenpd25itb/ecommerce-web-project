package vn.udn.vku.webbanquanao.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "san_pham")
@Data
public class SanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String tenSanPham;

    private String moTa;
    private Double giaBan;
    private String hinhAnh;

    @ManyToOne
    @JoinColumn(name = "danh_muc_id")
    private DanhMuc danhMuc;
}