package com.shashi.srv;

import java.io.IOException;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.shashi.utility.MailMessage;
import com.shashi.beans.FeedbackBean;
import com.shashi.service.impl.FeedbackServiceImpl;

/**
 * Servlet implementation class fansMessage
 */
@WebServlet("/fansMessage")
public class FansMessage extends HttpServlet {
	private static final long serialVersionUID = 1L;

	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		response.setContentType("text/html");
		String name = request.getParameter("name");
		String email = request.getParameter("email");
		String comments = request.getParameter("feedback");

		// Save feedback to database
		FeedbackBean feedback = new FeedbackBean(name, email, comments);
		FeedbackServiceImpl feedbackService = new FeedbackServiceImpl();
		boolean saved = feedbackService.addFeedback(feedback);

		response.setContentType("text/html");
		String htmlTextMessage = "" + "<html>" + "<body>"
				+ "<h2 style='color:blue;'>Message to Tech Cart</h2>" + ""
				+ "Customer Message Received !!<br/><br/> Name: " + name + "," + "<br/><br/> Email Id: " + email
				+ "<br><br/>" + "Feedback: " + "<span style='color:grey;'>" + comments + "</span>"
				+ "<br/><br/>We are glad that customer are choosing us! <br/><br/>Thanks & Regards<br/><br/>Auto Generated Mail"
				+ "</body>" + "</html>";
		String message = MailMessage.sendMessage("techcart24x7@gmail.com", "Customer Message | " + name + " | " + email,
				htmlTextMessage);
		if ("SUCCESS".equals(message) && saved) {
			message = "Feedback Sent Successfully";
		} else if (!saved) {
			message = "Failed to save feedback to database";
		} else {
			message = "Failed: Please Configure mailer.email and password in application.properties first";
		}
		RequestDispatcher rd = request.getRequestDispatcher("index.jsp");

		rd.include(request, response);

		response.getWriter().print("<script>alert('" + message + "')</script>");

	}

	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		doGet(request, response);
	}

}
