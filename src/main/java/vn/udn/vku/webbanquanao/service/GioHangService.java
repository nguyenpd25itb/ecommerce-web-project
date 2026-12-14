package vn.udn.vku.webbanquanao.service;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.udn.vku.webbanquanao.dto.CartItem;
import vn.udn.vku.webbanquanao.model.BienTheSanPham;
import vn.udn.vku.webbanquanao.repository.BienTheSanPhamRepo;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GioHangService {

    private static final String SESSION_CART_KEY = "GIO_HANG";
    private final BienTheSanPhamRepo bienTheRepo;

    @SuppressWarnings("unchecked")
    public List<CartItem> layGioHang(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute(SESSION_CART_KEY);
        if (cart == null) {
            cart = new ArrayList<>();
            session.setAttribute(SESSION_CART_KEY, cart);
        }
        return cart;
    }

    public Double tinhTongTien(List<CartItem> cart) {
        double total = 0.0;
        for (CartItem item : cart) {
            total += item.getThanhTien();
        }
        return total;
    }

    /**
     * Thêm sản phẩm vào giỏ hàng.
     * @return URL redirect phù hợp (nếu lỗi hoặc hết hàng thì quay về trang chủ / chi tiết SP).
     */
    public String themVaoGio(Long bienTheId, int soLuong, HttpSession session) {
        if (soLuong < 1) soLuong = 1;

        BienTheSanPham bt = bienTheRepo.findById(bienTheId).orElse(null);
        if (bt == null || bt.getSanPham() == null) {
            return "redirect:/";
        }

        int tonKho = bt.getSoLuongTon() != null ? bt.getSoLuongTon() : 0;
        if (tonKho <= 0) {
            return "redirect:/san-pham/" + bt.getSanPham().getId();
        }

        int soLuongHopLe = Math.min(soLuong, tonKho);
        List<CartItem> cart = layGioHang(session);

        boolean daCo = false;
        for (CartItem item : cart) {
            if (item.getBienTheId().equals(bienTheId)) {
                item.setSoLuong(Math.min(item.getSoLuong() + soLuongHopLe, tonKho));
                daCo = true;
                break;
            }
        }

        if (!daCo) {
            Double gia = bt.getSanPham().getGiaBan() != null ? bt.getSanPham().getGiaBan() : 0.0;
            cart.add(new CartItem(
                    bt.getId(),
                    bt.getSanPham().getTenSanPham(),
                    bt.getMauSac(),
                    bt.getKichThuoc(),
                    bt.getSanPham().getHinhAnh(),
                    gia,
                    soLuongHopLe
            ));
        }

        return "redirect:/gio-hang";
    }

    public void capNhatSoLuong(Long bienTheId, int soLuong, HttpSession session) {
        List<CartItem> cart = layGioHang(session);
        Iterator<CartItem> it = cart.iterator();
        while (it.hasNext()) {
            CartItem item = it.next();
            if (item.getBienTheId().equals(bienTheId)) {
                if (soLuong <= 0) {
                    it.remove();
                } else {
                    BienTheSanPham bt = bienTheRepo.findById(bienTheId).orElse(null);
                    int tonKho = (bt != null && bt.getSoLuongTon() != null) ? bt.getSoLuongTon() : soLuong;
                    item.setSoLuong(Math.min(soLuong, Math.max(tonKho, 1)));
                }
                break;
            }
        }
    }

    public void xoaKhoiGio(Long bienTheId, HttpSession session) {
        List<CartItem> cart = layGioHang(session);
        cart.removeIf(item -> item.getBienTheId().equals(bienTheId));
    }

    public void xoaToanBoGio(HttpSession session) {
        session.removeAttribute(SESSION_CART_KEY);
    }
}