<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Sign in | Omnix</title><sec:csrfMetaTags />
<style>
*{box-sizing:border-box}body{margin:0;min-height:100vh;display:grid;place-items:center;background:#f4f7fb;font-family:Segoe UI,Arial,sans-serif;color:#172033}
.card{width:min(420px,92vw);background:#fff;padding:34px;border-radius:18px;box-shadow:0 12px 40px #18294a14}
h1{margin:0 0 8px}p{color:#64748b}label{display:block;margin:18px 0 6px;font-weight:600}input{width:100%;padding:12px;border:1px solid #cbd5e1;border-radius:9px;font-size:16px}
button{width:100%;margin-top:22px;padding:12px;border:0;border-radius:9px;background:#1677ed;color:white;font-weight:700;font-size:16px;cursor:pointer}
.notice{padding:10px;background:#eff6ff;border-radius:8px;color:#1d4ed8}.error{color:#b91c1c}.muted{text-align:center;margin-top:20px}
</style></head><body><main class="card"><h1>Welcome back</h1><p>Sign in to continue to Omnix AI Copilot.</p>
<% if (request.getParameter("error") != null) { %><p class="error">Invalid username or password.</p><% } %>
<% if (request.getParameter("logout") != null) { %><p class="notice">You have been signed out.</p><% } %>
<% if (Boolean.TRUE.equals(request.getAttribute("registered"))) { %><p class="notice">Account created. Please sign in.</p><% } %>
<form method="post" action="/login"><sec:csrfInput />
<label for="username">Username</label><input id="username" name="username" autocomplete="username" required maxlength="40">
<label for="password">Password</label><input id="password" name="password" type="password" autocomplete="current-password" required>
<button type="submit">Sign in</button></form><div class="muted">New to Omnix? <a href="/register">Create an account</a></div></main></body></html>