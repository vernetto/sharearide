import { useState } from "react";
import { NavLink, Outlet } from "react-router-dom";
import { useTranslation } from "react-i18next";
import { useAuth } from "../auth/AuthContext";
import { LanguageSwitcher } from "./LanguageSwitcher";
import { NotificationBell } from "../features/notifications/NotificationBell";

const navLinkClass = ({ isActive }: { isActive: boolean }) =>
  `rounded-md px-3 py-2 text-sm font-medium ${
    isActive ? "bg-brand-100 text-brand-700" : "text-gray-600 hover:bg-gray-100 hover:text-gray-900"
  }`;

const mobileNavLinkClass = ({ isActive }: { isActive: boolean }) =>
  `block rounded-md px-3 py-2 text-sm font-medium ${
    isActive ? "bg-brand-100 text-brand-700" : "text-gray-700 hover:bg-gray-100"
  }`;

export function Layout() {
  const { t } = useTranslation();
  const { user, logout } = useAuth();
  const [isMenuOpen, setIsMenuOpen] = useState(false);

  return (
    <div className="min-h-screen bg-gray-50">
      <header className="border-b border-gray-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-4 py-3">
          <div className="flex items-center gap-6">
            <span className="text-lg font-bold text-brand-700">{t("app.name")}</span>
            <nav className="hidden items-center gap-1 sm:flex">
              <NavLink to="/communities" className={navLinkClass}>
                {t("nav.communities")}
              </NavLink>
              <NavLink to="/inbox" className={navLinkClass}>
                {t("nav.inbox")}
              </NavLink>
              <NavLink to="/alerts" className={navLinkClass}>
                {t("nav.alerts")}
              </NavLink>
            </nav>
          </div>
          <div className="flex items-center gap-2 sm:gap-3">
            <div className="hidden items-center gap-3 sm:flex">
              <LanguageSwitcher />
              <NavLink to="/profile" className="text-sm font-medium text-gray-700 hover:text-gray-900">
                {user?.displayName}
              </NavLink>
              <button
                type="button"
                onClick={logout}
                className="rounded-md px-3 py-2 text-sm font-medium text-gray-500 hover:bg-gray-100 hover:text-gray-900"
              >
                {t("nav.logout")}
              </button>
            </div>
            <NotificationBell />
            <button
              type="button"
              aria-label="Menu"
              aria-expanded={isMenuOpen}
              onClick={() => setIsMenuOpen((open) => !open)}
              className="rounded-md p-2 text-gray-500 hover:bg-gray-100 sm:hidden"
            >
              <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth={2} className="h-5 w-5">
                {isMenuOpen ? (
                  <path strokeLinecap="round" strokeLinejoin="round" d="M6 18 18 6M6 6l12 12" />
                ) : (
                  <path strokeLinecap="round" strokeLinejoin="round" d="M3.75 6.75h16.5M3.75 12h16.5M3.75 17.25h16.5" />
                )}
              </svg>
            </button>
          </div>
        </div>
        {isMenuOpen && (
          <nav className="space-y-1 border-t border-gray-100 px-4 py-3 sm:hidden">
            <NavLink to="/communities" className={mobileNavLinkClass} onClick={() => setIsMenuOpen(false)}>
              {t("nav.communities")}
            </NavLink>
            <NavLink to="/inbox" className={mobileNavLinkClass} onClick={() => setIsMenuOpen(false)}>
              {t("nav.inbox")}
            </NavLink>
            <NavLink to="/alerts" className={mobileNavLinkClass} onClick={() => setIsMenuOpen(false)}>
              {t("nav.alerts")}
            </NavLink>
            <NavLink to="/profile" className={mobileNavLinkClass} onClick={() => setIsMenuOpen(false)}>
              {user?.displayName}
            </NavLink>
            <div className="flex items-center justify-between px-3 pt-2">
              <LanguageSwitcher />
              <button type="button" onClick={logout} className="text-sm font-medium text-gray-500 hover:text-gray-900">
                {t("nav.logout")}
              </button>
            </div>
          </nav>
        )}
      </header>
      <main className="mx-auto max-w-6xl px-4 py-6">
        <Outlet />
      </main>
    </div>
  );
}
