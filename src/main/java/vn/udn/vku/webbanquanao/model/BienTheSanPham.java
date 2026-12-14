package vn.udn.vku.webbanquanao.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

@Entity
@Table(name = "bien_the_san_pham")
@Data
public class BienTheSanPham {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String mauSac;
    private String kichThuoc;
    private Integer soLuongTon;

    @ManyToOne
    @JoinColumn(name = "san_pham_id")
    @ToString.Exclude
    private SanPham sanPham;
}