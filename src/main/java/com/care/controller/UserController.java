package com.care.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.SessionAttributes;

import com.care.model.LoginuserBean;
import com.care.model.User;
import com.care.service.UserService;

@Controller
@SessionAttributes("LoginuserBean")
public class UserController {

	@Autowired
	private UserService userService;

	@GetMapping("/dashboard")
	public String dashboard(Model model, @ModelAttribute("LoginuserBean") LoginuserBean lub) {
		return "user/dashboard";
	}

	@GetMapping("/newuser")
	public String addUserForm(Model model, @ModelAttribute("LoginuserBean") LoginuserBean lub) {
		model.addAttribute("user", new User());
		model.addAttribute("isNewStaff", true);
		return "user/newuser";
	}

	@PostMapping("/saveuser")
	public String saveUser(@ModelAttribute User user, @ModelAttribute("LoginuserBean") LoginuserBean lub)
			throws Exception {
		boolean emailExists = userService.emailExists(user.getEmail());
		if (!emailExists) {
			userService.saveUser(user);
		}
		return "redirect:/dashboard";
	}

	// List Medical Staff
	@GetMapping("/allstaff")
	public String usersList(Model model) throws Exception {
		List<User> users = userService.getAllMedicalStaff();
		model.addAttribute("users", users);
		return "user/allusers";
	}

}
