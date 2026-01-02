package com.shashi.srv;

import java.io.IOException;
import java.util.Random;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import com.shashi.service.impl.UserServiceImpl;
import com.shashi.utility.MailMessage;

/**
 * Servlet implementation class ChangePasswordSrv
 */
public class ChangePasswordSrv extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public ChangePasswordSrv() {
        super();
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String email = request.getParameter("email");
        String code = request.getParameter("code");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirm_password");

        UserServiceImpl udao = new UserServiceImpl();
        HttpSession session = request.getSession();

        if (email != null && code == null && password == null) {
            // Step 1: Send OTP to email
            if (udao.isRegistered(email)) {
                Random rand = new Random();
                int otp = rand.nextInt(999999);
                session.setAttribute("otp", String.valueOf(otp));
                session.setAttribute("email", email);
                MailMessage.sendMessage(email, "Password Reset OTP", "Your OTP for password reset is: " + otp);
                RequestDispatcher rd = request
                        .getRequestDispatcher("codeVerification.jsp?message=OTP sent to your email");
                rd.forward(request, response);
            } else {
                RequestDispatcher rd = request.getRequestDispatcher("forgetPassword.jsp?message=Email not registered");
                rd.forward(request, response);
            }
        } else if (code != null && password == null) {
            // Step 2: Verify OTP
            String sessionOtp = (String) session.getAttribute("otp");
            if (sessionOtp != null && sessionOtp.equals(code)) {
                RequestDispatcher rd = request.getRequestDispatcher("updatePassword.jsp");
                rd.forward(request, response);
            } else {
                RequestDispatcher rd = request.getRequestDispatcher("codeVerification.jsp?message=Invalid OTP");
                rd.forward(request, response);
            }
        } else if (password != null && confirmPassword != null) {
            // Step 3: Update password
            if (password.equals(confirmPassword)) {
                String sessionEmail = (String) session.getAttribute("email");
                if (sessionEmail != null) {
                    String updateStatus = udao.updatePassword(sessionEmail, password);
                    if ("Password Updated Successfully!".equals(updateStatus)) {
                        session.invalidate();
                        RequestDispatcher rd = request
                                .getRequestDispatcher("login.jsp?message=Password changed successfully");
                        rd.forward(request, response);
                    } else {
                        RequestDispatcher rd = request
                                .getRequestDispatcher("updatePassword.jsp?message=" + updateStatus);
                        rd.forward(request, response);
                    }
                } else {
                    RequestDispatcher rd = request.getRequestDispatcher("updatePassword.jsp?message=Session expired");
                    rd.forward(request, response);
                }
            } else {
                RequestDispatcher rd = request
                        .getRequestDispatcher("updatePassword.jsp?message=Passwords do not match");
                rd.forward(request, response);
            }
        } else {
            RequestDispatcher rd = request.getRequestDispatcher("forgetPassword.jsp");
            rd.forward(request, response);
        }
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        doGet(request, response);
    }

}
