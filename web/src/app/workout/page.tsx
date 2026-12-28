"use client";
import { useEffect, useMemo, useState } from "react";
import { Check, ChevronDown, CirclePlus, Clock3, Dumbbell, Pause, Play, Save, Trash2, X } from "lucide-react";
import { EXERCISES } from "@/lib/exercises";
import { getActiveWorkout, getWorkouts, saveActiveWorkout, saveWorkouts } from "@/lib/storage";
import type { LoggedSet, WorkoutExercise, WorkoutSession } from "@/lib/types";
import { makeId } from "@/lib/types";
export default function WorkoutPage(){
 const [session,setSession]=useState<WorkoutSession|null>(null);
 const [ready,setReady]=useState(false);
 const [seconds,setSeconds]=useState(0);
 const [rest,setRest]=useState(150);
 const [resting,setResting]=useState(false);
 const [picker,setPicker]=useState(false);
 const [search,setSearch]=useState("");
 useEffect(()=>{const saved=getActiveWorkout();setSession(saved);setReady(true);},[]);
 useEffect(()=>{if(!session)return;setSeconds(Math.max(0,Math.floor((Date.now()-session.startedAt)/1000)));const id=window.setInterval(()=>setSeconds(Math.max(0,Math.floor((Date.now()-session.startedAt)/1000))),1000);return()=>clearInterval(id)},[session?.id,session?.startedAt]);
 useEffect(()=>{if(!resting)return;const id=window.setInterval(()=>setRest(v=>{if(v<=1){setResting(false);return 0}return v-1}),1000);return()=>clearInterval(id)},[resting]);
 const update=(next:WorkoutSession)=>{setSession(next);saveActiveWorkout(next)};
 const start=()=>{const w:WorkoutSession={id:makeId(),title:"Workout",startedAt:Date.now(),exercises:[],notes:""};update(w)};
 const addExercise=(exId:string)=>{if(!session)return;const ex=EXERCISES.find(x=>x.id===exId);if(!ex||session.exercises.some(x=>x.exerciseId===exId))return;const item:WorkoutExercise={id:makeId(),exerciseId:ex.id,name:ex.name,restSeconds:150,sets:[newSet()]};update({...session,exercises:[...session.exercises,item]});setPicker(false);setSearch("")};
 const newSet=():LoggedSet=>({id:makeId(),weight:0,reps:10,completed:false,kind:"normal",createdAt:Date.now()});
 const changeSet=(exerciseId:string,setId:string,patch:Partial<LoggedSet>)=>{if(!session)return;update({...session,exercises:session.exercises.map(e=>e.id!==exerciseId?e:{...e,sets:e.sets.map(s=>s.id===setId?{...s,...patch}:s)})})};
 const done=()=>{if(!session)return;const completed={...session,finishedAt:Date.now()};saveWorkouts([completed,...getWorkouts()]);saveActiveWorkout(null);setSession(null);setSeconds(0)};
 const totalSets=session?.exercises.reduce((a,e)=>a+e.sets.filter(s=>s.completed).length,0)||0;
 const volume=session?.exercises.reduce((a,e)=>a+e.sets.filter(s=>s.completed).reduce((n,s)=>n+s.weight*s.reps,0),0)||0;
 const filtered=useMemo(()=>EXERCISES.filter(e=>e.name.toLowerCase().includes(search.toLowerCase())||e.muscle.toLowerCase().includes(search.toLowerCase())),[search]);
 const fmt=(n:number)=>`${Math.floor(n/60).toString().padStart(2,"0")}:${(n%60).toString().padStart(2,"0")}`;
 if(!ready)return <div className="loading-card">Loading workout…</div>;
 if(!session)return <div className="page-stack"><div className="page-heading"><div><div className="eyebrow">TRAINING SESSION</div><h1>Start a workout</h1><p>Log your sets as you train. Your session is saved on this device.</p></div></div><div className="start-workout-card"><div className="start-workout-art"><Dumbbell size={36}/></div><h2>Ready when you are.</h2><p>Start an empty workout and add exercises as you go, or choose a routine from your library.</p><button className="button primary" onClick={start}><Play size={17}/> Start empty workout</button><a className="button secondary" href="/routines">Browse routines</a></div></div>;
 return <div className="page-stack">
  <div className="page-heading"><div><div className="eyebrow">LIVE WORKOUT</div><h1>{session.title}</h1><p>Started {new Date(session.startedAt).toLocaleTimeString([], {hour:"2-digit",minute:"2-digit"})} · Your changes save automatically</p></div><button className="button danger-ghost" onClick={()=>{if(confirm("Discard this workout?")){saveActiveWorkout(null);setSession(null)}}}><Trash2 size={16}/> Discard</button></div>
  <div className="live-stats"><div><small>Duration</small><b>{fmt(seconds)}</b></div><div><small>Completed sets</small><b>{totalSets}</b></div><div><small>Volume</small><b>{Math.round(volume).toLocaleString()} kg</b></div><button className="button primary" onClick={done}><Save size={16}/> Finish workout</button></div>
  {session.exercises.map((ex,index)=><section className="panel exercise-log" key={ex.id}><div className="exercise-log-head"><div className="exercise-number">{index+1}</div><div className="exercise-log-title"><b>{ex.name}</b><small>{EXERCISES.find(x=>x.id===ex.exerciseId)?.muscle||"Exercise"}</small></div><button className="icon-button" onClick={()=>update({...session,exercises:session.exercises.filter(x=>x.id!==ex.id)})} aria-label="Remove exercise"><X size={17}/></button></div>
   <div className="set-table"><div className="set-table-head"><span>SET</span><span>PREVIOUS</span><span>KG</span><span>REPS</span><span>DONE</span></div>
   {ex.sets.map((s,i)=><div className={s.completed?"set-row completed":"set-row"} key={s.id}><span className="set-index">{i+1}</span><span className="previous-set">—</span><input aria-label="Weight in kilograms" type="number" min="0" step="0.5" value={s.weight} onChange={e=>changeSet(ex.id,s.id,{weight:Number(e.target.value)})}/><input aria-label="Repetitions" type="number" min="0" step="1" value={s.reps} onChange={e=>changeSet(ex.id,s.id,{reps:Number(e.target.value)})}/><button className={s.completed?"set-check checked":"set-check"} onClick={()=>{changeSet(ex.id,s.id,{completed:!s.completed});if(!s.completed){setRest(150);setResting(true)}}} aria-label="Complete set">{s.completed?<Check size={16}/>:<span/>}</button></div>)}
   </div><div className="exercise-log-actions"><button className="subtle-action" onClick={()=>update({...session,exercises:session.exercises.map(e=>e.id===ex.id?{...e,sets:[...e.sets,newSet()]}:e)})}><CirclePlus size={15}/> Add set</button><button className="subtle-action" onClick={()=>{setRest(150);setResting(true)}}><Clock3 size={15}/> Rest 2:30</button></div>
  </section>)}
  <button className="add-exercise-button" onClick={()=>setPicker(true)}><CirclePlus size={19}/> Add exercise</button>
  {resting&&<div className="rest-widget"><div><small>REST TIMER</small><b>{fmt(rest)}</b></div><button onClick={()=>setRest(v=>v+15)}>+15s</button><button onClick={()=>setRest(v=>Math.max(0,v-15))}>−15s</button><button onClick={()=>setResting(false)}><Pause size={15}/> Skip</button></div>}
  {picker&&<div className="modal-backdrop" onClick={()=>setPicker(false)}><div className="modal-card" onClick={e=>e.stopPropagation()}><div className="modal-heading"><div><h2>Add exercise</h2><p>Search by exercise or muscle group</p></div><button className="icon-button" onClick={()=>setPicker(false)}><X size={18}/></button></div><input className="search-field" placeholder="Search exercises…" value={search} onChange={e=>setSearch(e.target.value)}/><div className="exercise-picker-list">{filtered.map(ex=><button key={ex.id} className="picker-row" onClick={()=>addExercise(ex.id)}><span className="picker-icon"><Dumbbell size={16}/></span><span><b>{ex.name}</b><small>{ex.muscle} · {ex.equipment}</small></span><CirclePlus size={17}/></button>)}</div></div></div>}
 </div>;
}