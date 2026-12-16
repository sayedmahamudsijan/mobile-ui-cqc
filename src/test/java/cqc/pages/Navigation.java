package cqc.pages;

import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public final class Navigation extends BasePage {
    public static final By HOME = id("Home-screen");
    public static final By LOGIN = id("Login-screen");
    public static final By FORMS = id("Forms-screen");
    public static final By SWIPE = id("Swipe-screen");
    public static final By DRAG = id("Drag-drop-screen");
    public static final By DATA = id("DataManagement-screen");
    public static final By MENU_PANEL = id("tab-side-menu-panel");
    public static final String[] TABS = {"Home", "Webview", "Login", "Forms", "Swipe", "Drag", "Menu"};

    public Navigation(AndroidDriver driver) {
        super(driver);
    }

    public void open(String tab, By screen) {
        hideKeyboard();
        tap(id(tab));
        shown(screen);
    }

    public void verifyTabs() {
        for (String tab : TABS) {
            shown(id(tab));
        }
    }

    public void verifyHome() {
        shown(HOME);
        shown(text("WEBDRIVER"));
        shown(text("Demo app for the appium-boilerplate"));
        verifyTabs();
    }

    public void openData() {
        tap(id("Menu"));
        shown(MENU_PANEL);
        shown(text("Menu"));
        for (String route : new String[]{"home", "webview", "login", "forms", "swipe", "drag", "permissions", "data-management"}) {
            scrollTo(MENU_PANEL, id("side-menu-item-" + route));
        }
        tap(id("side-menu-item-data-management"));
        hidden(MENU_PANEL);
        shown(DATA);
        shown(text("Data management"));
    }
}
