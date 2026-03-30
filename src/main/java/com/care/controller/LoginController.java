package com.care.controller;

import java.sql.SQLException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.care.model.LoginuserBean;
import com.care.model.User;
import com.care.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
@SessionAttributes("LoginuserBean")
public class LoginController {

	@Autowired
	private UserService userService;

	@GetMapping("/index")
	public String home() {
		return "util/index";
	}

	@GetMapping("/login")
	public String login() {
		return "util/login";
	}

	@PostMapping("/loginreq")
	public String doLogin(@RequestParam("email") String username, @RequestParam("password") String password,
			Model model, HttpSession session, RedirectAttributes redirectAttributes) throws SQLException {

		User user = userService.checkUserLogin(username, password);
		if (user == null) {
			redirectAttributes.addFlashAttribute("errorMsg", "Invalid username or password");
			return "redirect:/login";
		}
		try {

			if ("ADMIN".equals(user.getRole())) {

				User udata = userService.getUsersbyemail(user.getEmail());

				LoginuserBean lub = new LoginuserBean();

				lub.setLoginFullName(udata.getFullName());
				lub.setLoginEmail(udata.getEmail());
				lub.setLoginId(udata.getId());
				lub.setLoginSpecialization(udata.getSpecialization());

				model.addAttribute("udata", udata);
				model.addAttribute("LoginuserBean", lub);

				return "redirect:/dashboard";

			} else if ("DOCTOR".equals(user.getRole())) {

				User udata = userService.getUsersbyemail(user.getEmail());
				LoginuserBean lub = new LoginuserBean();
				lub.setLoginFullName(udata.getFullName());
				lub.setLoginEmail(udata.getEmail());
				lub.setLoginId(udata.getId());

				model.addAttribute("udata", udata);
				model.addAttribute("LoginuserBean", lub);

				return "redirect:/doctordashboard";
			} else if ("RECEPTIONIST".equals(user.getRole())) {

				User udata = userService.getUsersbyemail(user.getEmail());
				LoginuserBean lub = new LoginuserBean();
				lub.setLoginFullName(udata.getFullName());
				lub.setLoginEmail(udata.getEmail());
				lub.setLoginId(udata.getId());

				model.addAttribute("udata", udata);
				model.addAttribute("LoginuserBean", lub);

				return "redirect:/employeedashboard";

			} else if ("ACCOUNTANT".equals(user.getRole())) {

				User udata = userService.getUsersbyemail(user.getEmail());
				LoginuserBean lub = new LoginuserBean();
				lub.setLoginFullName(udata.getFullName());
				lub.setLoginEmail(udata.getEmail());
				lub.setLoginId(udata.getId());

				model.addAttribute("udata", udata);
				model.addAttribute("LoginuserBean", lub);

				return "redirect:/financedashboard";

			}
		} catch (Exception e) {
			e.printStackTrace();
			redirectAttributes.addFlashAttribute("errorMsg", "An error occurred. Please try again.");
			return "redirect:/login";
		}

		return "redirect:/login";
	}

	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/login";
	}

}
