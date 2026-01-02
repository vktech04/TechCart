<%@ page language="java" contentType="text/html; charset=ISO-8859-1"
    pageEncoding="ISO-8859-1"%>
<!DOCTYPE html>
<html>
<head>
<meta charset="ISO-8859-1">
<title>Code Verification</title>
<link rel="stylesheet"
	href="https://maxcdn.bootstrapcdn.com/bootstrap/3.4.0/css/bootstrap.min.css">
<link rel="stylesheet" href="css/changes.css">
<script
	src="https://ajax.googleapis.com/ajax/libs/jquery/3.4.1/jquery.min.js"></script>
<script
	src="https://maxcdn.bootstrapcdn.com/bootstrap/3.4.0/js/bootstrap.min.js"></script>
<style>
label {
	font-weight: bold;
}
</style>
</head>
<body style="background-color: #e3e2e9;">
	<%@ include file="header.jsp"%>

	<div class="container-fluid">
		<div class="row" style="margin-top: 50px;">
			<div class="col-md-4 col-md-offset-4">
				<div class="card" style="border: 2px solid black; border-radius: 10px; background-color: #FFE5CC; padding: 10px;">
					<div class="card-body px-5">
						<h3 class="text-center mt-3">Code Verification</h3>
						<%
						String message = request.getParameter("message");
						if (message != null) {
						%>
						<p style="color: blue;"><%=message%></p>
						<%
						}
						%>
						<form action="./ChangePasswordSrv" method="post">
							<div class="mb-3">
								<label class="form-label">OTP</label> <input type="number"
									name="code" placeholder="Enter verification code" class="form-control"
									required>
							</div>
							<div class="container text-center">
								<button type="submit" class="btn btn-outline-primary me-3">Submit</button>
							</div>
						</form>
					</div>
				</div>
			</div>
		</div>
	</div>

	<%@ include file="footer.html"%>
</body>
</html>
