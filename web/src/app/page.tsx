"use client";
import Link from "next/link";
import { useEffect, useMemo, useState } from "react";
import { ArrowRight, CalendarDays, Clock3, Dumbbell, Flame, Plus, TrendingUp, Trophy, Zap } from "lucide-react";
import { getActiveWorkout, getWorkouts } from "@/lib/storage";
import type { WorkoutSession } from "@/lib/types";
export default function HomePage() {
  const [workouts,setWorkouts] = useState<WorkoutSession[]>([]);
  const [active,setActive] = useState<WorkoutSession|null>(null);
  useEffect(()=>{setWorkouts(getWorkouts());setActive(getActiveWorkout());},[]);
  const stats = useMemo(()=>({count:workouts.length,volume:workouts.reduce((a,w)=>a+w.exercises.reduce((x,e)=>x+e.sets.filter(s=>s.completed).reduce((n,s)=>n+s.weight*s.reps,0),0),0),minutes:workouts.reduce((a,w)=>a+Math.max(0,Math.round(((w.finishedAt||w.startedAt)-w.startedAt)/60000)),0)}),[workouts]);
  const recent = workouts.slice().sort((a,b)=>(b.finishedAt||b.startedAt)-(a.finishedAt||a.startedAt)).slice(0,4);
  return <div className="page-stack">
    <div className="page-heading"><div><div className="eyebrow">MONDAY, DECEMBER 28</div><h1>Good evening, Alex <span className="wave">✦</span></h1><p>Consistency beats intensity. Ready for your next session?</p></div><Link className="button primary" href="/workout"><Plus size={18}/> Start workout</Link></div>
    {active && <Link href="/workout" className="resume-card"><div className="resume-icon"><Zap size={20}/></div><div className="resume-copy"><b>Workout in progress</b><span>{active.title} · Started {new Date(active.startedAt).toLocaleTimeString([], {hour:"2-digit",minute:"2-digit"})}</span></div><span className="resume-action">Resume <ArrowRight size={16}/></span></Link>}
    <section className="stat-grid">
      <div className="stat-card"><div className="stat-top"><span>Workouts logged</span><Dumbbell size={17}/></div><strong>{stats.count}</strong><small>All time</small></div>
      <div className="stat-card"><div className="stat-top"><span>Total volume</span><TrendingUp size={17}/></div><strong>{Math.round(stats.volume).toLocaleString()} <em>kg</em></strong><small>Completed sets only</small></div>
      <div className="stat-card"><div className="stat-top"><span>Training time</span><Clock3 size={17}/></div><strong>{Math.floor(stats.minutes/60)}h {stats.minutes%60}m</strong><small>Across saved sessions</small></div>
      <div className="stat-card"><div className="stat-top"><span>Personal records</span><Trophy size={17}/></div><strong>—</strong><small>Tracked as you train</small></div>
    </section>
    <div className="content-grid">
      <section className="panel"><div className="panel-heading"><div><h2>Recent workouts</h2><p>Your latest training sessions</p></div><Link href="/history" className="text-link">View history <ArrowRight size={15}/></Link></div>
        {recent.length ? <div className="workout-list">{recent.map(w=><div className="workout-row" key={w.id}><div className="workout-thumb"><Dumbbell size={18}/></div><div className="workout-meta"><b>{w.title}</b><span>{new Date(w.finishedAt||w.startedAt).toLocaleDateString()} · {w.exercises.length} exercises · {w.exercises.reduce((a,e)=>a+e.sets.filter(s=>s.completed).length,0)} sets</span></div><span className="workout-volume">{Math.round(w.exercises.reduce((a,e)=>a+e.sets.filter(s=>s.completed).reduce((n,s)=>n+s.weight*s.reps,0),0)).toLocaleString()} kg</span></div>)}</div> : <div className="empty-state"><div className="empty-icon"><CalendarDays size={22}/></div><b>Your training starts here</b><span>Log your first workout and your history will appear here.</span><Link className="button secondary" href="/workout">Start your first workout</Link></div>}
      </section>
      <section className="panel quick-panel"><div className="panel-heading"><div><h2>Quick start</h2><p>Jump straight into training</p></div><Flame size={19} className="muted-icon"/></div><Link href="/workout" className="quick-action"><span className="quick-icon blue"><Zap size={19}/></span><span><b>Empty workout</b><small>Build your session as you go</small></span><ArrowRight size={17}/></Link><Link href="/routines" className="quick-action"><span className="quick-icon violet"><CalendarDays size={19}/></span><span><b>Choose a routine</b><small>Start from a saved plan</small></span><ArrowRight size={17}/></Link><div className="tip-box"><Trophy size={17}/><span><b>Small progress adds up.</b><br/>Record your sets honestly. IronLog only counts completed sets.</span></div></section>
    </div>
  </div>;
}