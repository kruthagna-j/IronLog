"use client";
import type { Routine, WorkoutSession } from "./types";
const KEYS = { workouts: "ironlog.web.workouts.v1", routines: "ironlog.web.routines.v1", active: "ironlog.web.active.v1" };
function read<T>(key: string, fallback: T): T {
  if (typeof window === "undefined") return fallback;
  try { const raw = localStorage.getItem(key); return raw ? JSON.parse(raw) as T : fallback; } catch { return fallback; }
}
function write<T>(key: string, value: T) {
  if (typeof window !== "undefined") localStorage.setItem(key, JSON.stringify(value));
}
export const getWorkouts = () => read<WorkoutSession[]>(KEYS.workouts, []);
export const saveWorkouts = (value: WorkoutSession[]) => write(KEYS.workouts, value);
export const getRoutines = () => read<Routine[]>(KEYS.routines, []);
export const saveRoutines = (value: Routine[]) => write(KEYS.routines, value);
export const getActiveWorkout = () => read<WorkoutSession | null>(KEYS.active, null);
export const saveActiveWorkout = (value: WorkoutSession | null) => write(KEYS.active, value);
