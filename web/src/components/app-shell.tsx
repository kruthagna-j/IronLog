"use client";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { Activity, BarChart3, Dumbbell, History, House, LogIn, Settings, UserRound, Zap, LogOut } from "lucide-react";
import type { ReactNode } from "react";
import { useAuth } from "./auth-provider";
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
  const path = usePathname();const {user,logout,configured}=useAuth();
  return <div className="app-frame">
    <aside className="sidebar">
      <Link href="/" className="brand"><span className="brand-mark"><Activity size={20}/></span><span>iron<span className="brand-blue">log</span><small>WORKOUT TRACKER</small></span></Link>
      <div className="side-label">MENU</div>
      <nav>{links.map(({href,label,icon:Icon}) => <Link key={href} href={href} className={path===href || (href!=="/" && path.startsWith(href)) ? "nav-link active" : "nav-link"}><Icon size={18}/><span>{label}</span></Link>)}</nav>
      <div className="sidebar-bottom"><div className="offline-dot"/><span>{user?"Signed in · Cloud ready":"Local-first mode"}</span><Link href="/profile" aria-label="Settings"><Settings size={17}/></Link></div>
    </aside>
    <main className="main-area"><header className="topbar"><div className="mobile-brand"><Activity size={19}/> IronLog</div><div className="topbar-right"><span className="online-pill"><i/> {user?"Cloud account connected":"All changes saved locally"}</span>{configured&&!user&&<Link href="/login" className="topbar-login"><LogIn size={15}/> Sign in</Link>}{user&&<button className="topbar-login" onClick={()=>logout()}><LogOut size={15}/> Sign out</button>}<div className="avatar">{user?.email?.slice(0,2).toUpperCase()||"AR"}</div></div></header><div className="page-wrap">{children}</div></main>
    <nav className="mobile-nav">{links.slice(0,5).map(({href,label,icon:Icon})=><Link key={href} href={href} className={path===href ? "mobile-link active":"mobile-link"}><Icon size={19}/><span>{label}</span></Link>)}</nav>
  </div>;
}