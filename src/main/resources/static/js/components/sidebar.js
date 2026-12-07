document.addEventListener("DOMContentLoaded", () => {
    const sidebar = document.getElementById("sidebar");
    const toggleBtnHeader = document.getElementById("toggleSidebarHeader");
    const mainContent = document.querySelector(".main-content");
    const fptFooterMadeIn = document.getElementById("fpt-footer-made-in");

    const setCollapsed = (isCollapsed) => {
        sidebar?.classList.toggle("collapsed", isCollapsed);
        mainContent?.classList.toggle("expanded", isCollapsed);
        fptFooterMadeIn?.classList.toggle("d-none", isCollapsed);
        localStorage.setItem("sidebarCollapsed", String(isCollapsed));
    };

    setCollapsed(localStorage.getItem("sidebarCollapsed") === "true");

    toggleBtnHeader?.addEventListener("click", () => {
        setCollapsed(!sidebar.classList.contains("collapsed"));
    });
});
