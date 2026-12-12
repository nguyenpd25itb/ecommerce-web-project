package vn.udn.vku.webbanquanao.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vn.udn.vku.webbanquanao.model.DanhMuc;
import vn.udn.vku.webbanquanao.model.SanPham;
import vn.udn.vku.webbanquanao.repository.DanhMucRepo;
import vn.udn.vku.webbanquanao.repository.SanPhamRepo;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final SanPhamRepo sanPhamRepo;
    private final DanhMucRepo danhMucRepo;

    @GetMapping("/")
    public String trangChu(
            @RequestParam(name = "danhMucId", required = false) Long danhMucId,
            @RequestParam(name = "keyword", required = false) String keyword,
            Model model
    ) {
        List<DanhMuc> danhSachDanhMuc = danhMucRepo.findAll();
        List<SanPham> danhSachSanPham;

        if (danhMucId != null) {
            danhSachSanPham = sanPhamRepo.findAll().stream()
                    .filter(sp -> sp.getDanhMuc() != null && sp.getDanhMuc().getId().equals(danhMucId))
                    .toList();
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            String kw = keyword.trim().toLowerCase();
            danhSachSanPham = sanPhamRepo.findAll().stream()
                    .filter(sp -> sp.getTenSanPham() != null && sp.getTenSanPham().toLowerCase().contains(kw))
                    .toList();
        } else {
            danhSachSanPham = sanPhamRepo.findAll();
        }

        model.addAttribute("danhSachDanhMuc", danhSachDanhMuc);
        model.addAttribute("danhSachSanPham", danhSachSanPham);
        model.addAttribute("selectedDanhMucId", danhMucId);
        model.addAttribute("keyword", keyword);
        return "index";
    }
}