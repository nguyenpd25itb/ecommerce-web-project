package vn.udn.vku.webbanquanao.controller;

import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.udn.vku.webbanquanao.model.TaiKhoan;
import vn.udn.vku.webbanquanao.service.TaiKhoanService;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final TaiKhoanService taiKhoanService;

    @GetMapping("/dang-nhap")
    public String formDangNhap(HttpSession session) {
        if (session.getAttribute("USER_LOGIN") != null) {
            return "redirect:/";
        }
        return "dang-nhap";
    }

    @PostMapping("/dang-nhap")
    public String xuLyDangNhap(
            @RequestParam("tenDangNhap") String tenDangNhap,
            @RequestParam("matKhau") String matKhau,
            HttpSession session,
            Model model
    ) {
        TaiKhoan tk = taiKhoanService.dangNhap(tenDangNhap, matKhau);
        if (tk == null) {
            model.addAttribute("loi", "Sai tên đăng nhập hoặc mật khẩu!");
            model.addAttribute("tenDangNhap", tenDangNhap);
            return "dang-nhap";
        }

        session.setAttribute("USER_LOGIN", tk);
        return "redirect:/";
    }

    @GetMapping("/dang-ky")
    public String formDangKy(HttpSession session, Model model) {
        if (session.getAttribute("USER_LOGIN") != null) {
            return "redirect:/";
        }
        model.addAttribute("taiKhoan", new TaiKhoan());
        return "dang-ky";
    }

    @PostMapping("/dang-ky")
    public String xuLyDangKy(
            @ModelAttribute("taiKhoan") TaiKhoan taiKhoan,
            @RequestParam("xacNhanMatKhau") String xacNhanMatKhau,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        String loi = taiKhoanService.dangKy(taiKhoan, xacNhanMatKhau);
        if (loi != null) {
            model.addAttribute("loi", loi);
            return "dang-ky";
        }

        redirectAttributes.addFlashAttribute("thongBao", "Đăng ký thành công! Vui lòng đăng nhập.");
        return "redirect:/dang-nhap";
    }

    @GetMapping("/dang-xuat")
    public String dangXuat(HttpSession session) {
        session.removeAttribute("USER_LOGIN");
        return "redirect:/";
    }
}