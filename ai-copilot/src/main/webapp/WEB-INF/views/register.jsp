<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isELIgnored="false" %>
<%@ taglib prefix="form" uri="http://www.springframework.org/tags/form" %>
<%@ taglib prefix="sec" uri="http://www.springframework.org/security/tags" %>
<!DOCTYPE html><html><head><meta charset="UTF-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Create account | Omnix</title><sec:csrfMetaTags />
<style>
*{box-sizing:border-box}body{margin:0;min-height:100vh;display:grid;place-items:center;background:#f4f7fb;font-family:Segoe UI,Arial,sans-serif;color:#172033}
.card{width:min(440px,92vw);background:#fff;padding:34px;border-radius:18px;box-shadow:0 12px 40px #18294a14}
h1{margin:0 0 8px}p{color:#64748b}label{display:block;margin:18px 0 6px;font-weight:600}input{width:100%;padding:12px;border:1px solid #cbd5e1;border-radius:9px;font-size:16px}
button{width:100%;margin-top:22px;padding:12px;border:0;border-radius:9px;background:#1677ed;color:white;font-weight:700;font-size:16px;cursor:pointer}
.error{color:#b91c1c;font-size:13px}.muted{text-align:center;margin-top:20px}
</style></head><body><main class="card"><h1>Create your account</h1><p>Your chats will be private to your account.</p>
<form:form method="post" action="/register" modelAttribute="form"><sec:csrfInput />
<label for="username">Username</label><form:input path="username" id="username" autocomplete="username" maxlength="40"/><form:errors path="username" cssClass="error"/>
<label for="password">Password</label><form:password path="password" id="password" autocomplete="new-password"/><form:errors path="password" cssClass="error"/>
<button type="submit">Create account</button></form:form>
<div class="muted">Already registered? <a href="/login">Sign in</a></div></main></body></html>