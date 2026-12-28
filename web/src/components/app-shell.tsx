"use client";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { Activity, BarChart3, Dumbbell, History, House, Settings, UserRound, Zap } from "lucide-react";
import type { ReactNode } from "react";
const links = [
  { href: "/", label: "Home", icon: House },
  { href: "/workout", label: "Workout", icon: Zap },
  { href: "/routines", label: "Routines", icon: Activity },
  { href: "/exercises", label: "Exercises", icon: Dumbbell },
  { href: "/progress", label: "Progress", icon: BarChart3 },
  { href: "/history", label: "History", icon: History },
  { href: "/profile", label: "Profile", icon: UserRound }
];
export function AppShell({ children }: { children: ReactNode }) {
  const path = usePathname();
  return <div className="app-frame">
    <aside className="sidebar">
      <Link href="/" className="brand"><span className="brand-mark"><Activity size={20}/></span><span>iron<span className="brand-blue">log</span><small>WORKOUT TRACKER</small></span></Link>
      <div className="side-label">MENU</div>
      <nav>{links.map(({href,label,icon:Icon}) => <Link key={href} href={href} className={path===href || (href!=="/" && path.startsWith(href)) ? "nav-link active" : "nav-link"}><Icon size={18}/><span>{label}</span></Link>)}</nav>
      <div className="sidebar-bottom"><div className="offline-dot"/><span>Local-first mode</span><Link href="/profile" aria-label="Settings"><Settings size={17}/></Link></div>
    </aside>
    <main className="main-area"><header className="topbar"><div className="mobile-brand"><Activity size={19}/> IronLog</div><div className="topbar-right"><span className="online-pill"><i/> All changes saved locally</span><div className="avatar">AR</div></div></header><div className="page-wrap">{children}</div></main>
    <nav className="mobile-nav">{links.slice(0,5).map(({href,label,icon:Icon})=><Link key={href} href={href} className={path===href ? "mobile-link active":"mobile-link"}><Icon size={19}/><span>{label}</span></Link>)}</nav>
  </div>;
}