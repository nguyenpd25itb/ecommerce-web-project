package vn.udn.vku.webbanquanao.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import vn.udn.vku.webbanquanao.model.DanhMuc;
import vn.udn.vku.webbanquanao.repository.DanhMucRepo;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DanhMucService {

    private final DanhMucRepo danhMucRepo;

    public List<DanhMuc> layTatCaDanhMuc() {
        return danhMucRepo.findAll();
    }

    public void themDanhMuc(String tenDanhMuc) {
        if (tenDanhMuc == null || tenDanhMuc.trim().isEmpty()) return;
        DanhMuc dm = new DanhMuc();
        dm.setTenDanhMuc(tenDanhMuc.trim());
        danhMucRepo.save(dm);
    }

    public void xoaDanhMuc(Long id) {
        danhMucRepo.deleteById(id);
    }
}