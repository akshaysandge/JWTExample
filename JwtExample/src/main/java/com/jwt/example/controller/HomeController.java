package com.jwt.example.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jwt.example.service.UserService;

@RestController
public class HomeController {

    @Autowired
    private UserService userService;

    @GetMapping("/")
    public ResponseEntity<String> root() {
        String html = "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<title>JWT Example</title>" +
                "<style>" +
                "body { font-family: Arial, sans-serif; margin: 40px; background-color: #f5f5f5; }" +
                ".container { background-color: white; padding: 40px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); max-width: 600px; margin: 0 auto; }" +
                "h1 { color: #333; text-align: center; }" +
                "h2 { color: #555; font-size: 18px; margin-top: 30px; }" +
                "p { color: #666; line-height: 1.6; }" +
                ".code { background-color: #f8f9fa; padding: 15px; border-radius: 4px; border-left: 4px solid #007bff; margin: 15px 0; font-family: 'Courier New', monospace; font-size: 14px; overflow-x: auto; }" +
                ".endpoint { color: #28a745; font-weight: bold; }" +
                ".credentials { background-color: #fff3cd; padding: 15px; border-radius: 4px; margin: 15px 0; }" +
                ".credentials strong { color: #856404; }" +
                "</style>" +
                "<script src='http://localhost:35729/livereload.js?snipver=1'></script>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "<h1>🔐 JWT Example Application</h1>" +
                "<p style='text-align: center; color: #666;'>This application uses JWT (JSON Web Token) authentication via REST API.</p>" +
                
                "<h2>📝 How to Use:</h2>" +
                "<p><strong>Step 1:</strong> Use Postman or any API client to login:</p>" +
                "<div class='code'>" +
                "POST <span class='endpoint'>http://localhost:9090/api/auth/login</span><br>" +
                "Content-Type: application/json<br><br>" +
                "{" +
                "  \"username\": \"jane@example.com\",<br>" +
                "  \"password\": \"password123\"<br>" +
                "}" +
                "</div>" +
                
                "<p><strong>Step 2:</strong> Copy the token from the response</p>" +
                
                "<p><strong>Step 3:</strong> Use the token to access protected endpoints:</p>" +
                "<div class='code'>" +
                "GET <span class='endpoint'>http://localhost:9090/home/user</span><br>" +
                "Authorization: Bearer &lt;your-token&gt;" +
                "</div>" +
                
                "<div class='credentials'>" +
                "<strong>Test Credentials:</strong><br>" +
                "Username: <strong>jane@example.com</strong> or <strong>john@example.com</strong><br>" +
                "Password: <strong>password123</strong>" +
                "</div>" +
                
                "<p style='text-align: center; margin-top: 30px; color: #999; font-size: 14px;'>" +
                "💡 Use Postman, cURL, or any REST client to interact with the API" +
                "</p>" +
                "</div>" +
                "</body>" +
                "</html>";
        return ResponseEntity.ok().header("Content-Type", "text/html").body(html);
    }

    @GetMapping("/home")
    public ResponseEntity<String> home(Authentication authentication) {
        String username = authentication != null ? authentication.getName() : "Guest";
        String html = "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<title>Welcome</title>" +
                "<style>" +
                "body { font-family: Arial, sans-serif; margin: 40px; background-color: #f5f5f5; }" +
                ".container { background-color: white; padding: 30px; border-radius: 8px; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }" +
                "h1 { color: #333; }" +
                "p { color: #666; line-height: 1.6; }" +
                "a { color: #007bff; text-decoration: none; margin-right: 20px; }" +
                "a:hover { text-decoration: underline; }" +
                "</style>" +
                "<script src='http://localhost:35729/livereload.js?snipver=1'></script>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "<h1>Welcome to JWT Example Application!</h1>" +
                "<p>Hello, <strong>" + username + "</strong>! You have successfully logged in.</p>" +
                "<p>You can now access the following endpoints:</p>" +
                "<ul>" +
                "<li><a href='/home/user'>View Users (JSON)</a></li>" +
                "<li><a href='/logout'>Logout</a></li>" +
                "</ul>" +
                "</div>" +
                "</body>" +
                "</html>";
        return ResponseEntity.ok().header("Content-Type", "text/html").body(html);
    }

    @GetMapping("/home/user")
    public Object getUser() {
        System.out.println("HomeController: getUser method called");
        return userService.getUsers();
    }
}
