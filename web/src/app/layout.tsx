import type { Metadata } from "next";
import "./globals.css";
import "./features.css";
import { AppShell } from "@/components/app-shell";
export const metadata: Metadata = { title: "IronLog — Workout Tracker", description: "Train consistently. Track every rep." };
export default function RootLayout({ children }: Readonly<{ children: React.ReactNode }>) {
  return <html lang="en"><body><AppShell>{children}</AppShell></body></html>;
}