"use client";
import type {Routine,WorkoutSession} from "./types";
const K={workouts:"ironlog.web.workouts.v1",routines:"ironlog.web.routines.v1",active:"ironlog.web.active.v1"};
function read<T>(k:string,f:T):T{if(typeof window==="undefined")return f;try{const s=localStorage.getItem(k);return s?JSON.parse(s) as T:f}catch{return f}}
function write<T>(k:string,v:T){if(typeof window!=="undefined")localStorage.setItem(k,JSON.stringify(v))}
export const getWorkouts=()=>read<WorkoutSession[]>(K.workouts,[]);export const saveWorkouts=(v:WorkoutSession[])=>write(K.workouts,v);
export const getRoutines=()=>read<Routine[]>(K.routines,[]);export const saveRoutines=(v:Routine[])=>write(K.routines,v);
export const getActiveWorkout=()=>read<WorkoutSession|null>(K.active,null);export const saveActiveWorkout=(v:WorkoutSession|null)=>write(K.active,v);
