package vn.udn.vku.webbanquanao.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "don_hang")
@Data
public class DonHang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDateTime ngayDat = LocalDateTime.now();
    private Double tongTien;
    private String trangThai;

    // Bổ sung 2 trường còn thiếu
    private String hoTenNguoiNhan;
    private String ghiChu;

    // Giữ nguyên tên cũ của bạn
    private String diaChiGiao;
    private String soDienThoaiGiao;

    @ManyToOne
    @JoinColumn(name = "tai_khoan_id")
    private TaiKhoan taiKhoan;
}