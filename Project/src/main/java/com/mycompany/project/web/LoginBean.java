package com.mycompany.project.web;

import java.io.Serializable;
import javax.faces.application.FacesMessage;
import javax.faces.bean.ManagedBean;
import javax.faces.bean.SessionScoped;
import javax.faces.context.FacesContext;
import javax.servlet.http.HttpSession;

/**
 * Hard-coded HR staff login as allowed by the assignment brief.
 * JSF {@link ManagedBean} so the bean resolves even when CDI / Implicit CDI is off in GlassFish.
 */
@ManagedBean(name = "loginBean")
@SessionScoped
public class LoginBean implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final String STAFF_USER = "hrstaff";
    private static final String STAFF_PASSWORD = "training2026";

    private String username;
    private String password;

    public String login() {
        FacesContext ctx = FacesContext.getCurrentInstance();
        if (STAFF_USER.equals(username) && STAFF_PASSWORD.equals(password)) {
            HttpSession session = (HttpSession) ctx.getExternalContext().getSession(true);
            session.setAttribute(StaffAuthFilter.SESSION_FLAG, Boolean.TRUE);
            return "welcome?faces-redirect=true";
        }
        ctx.addMessage(null, new FacesMessage(FacesMessage.SEVERITY_ERROR, "Login failed", "Invalid user name or password."));
        return null;
    }

    public String logout() {
        FacesContext.getCurrentInstance().getExternalContext().invalidateSession();
        return "/login.xhtml?faces-redirect=true";
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
