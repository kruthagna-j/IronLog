"use client";
import { collection,doc,getDoc,getDocs,serverTimestamp,setDoc } from "firebase/firestore";
import { getFirebaseClient } from "./firebase";
import { getRoutines,getWorkouts,saveRoutines,saveWorkouts } from "./storage";
import type { Routine,WorkoutSession } from "./types";
function totals(w:WorkoutSession){const sets=w.exercises.flatMap(e=>e.sets).filter(s=>s.completed);return{volume:sets.reduce((a,s)=>a+s.weight*s.reps,0),sets:sets.length,reps:sets.reduce((a,s)=>a+s.reps,0)}}
export async function syncIronLogCloud(uid:string){
 const client=getFirebaseClient();if(!client)throw new Error("Firebase web configuration is not set up yet.");
 const {db}=client;
 const workoutRef=collection(db,"users",uid,"workouts");
 const routineRef=collection(db,"users",uid,"routines");
 const [cloudWorkouts,cloudRoutines]=await Promise.all([getDocs(workoutRef),getDocs(routineRef)]);
 const remoteW:WorkoutSession[]=cloudWorkouts.docs.flatMap(s=>{try{return s.data().payloadJson?[JSON.parse(s.data().payloadJson) as WorkoutSession]:[]}catch{return[]}});
 const remoteR:Routine[]=cloudRoutines.docs.flatMap(s=>{try{return s.data().payloadJson?[JSON.parse(s.data().payloadJson) as Routine]:[]}catch{return[]}});
 const localW=getWorkouts(),localR=getRoutines();
 const mergedW=new Map<string,WorkoutSession>();remoteW.forEach(x=>mergedW.set(x.id,x));localW.forEach(x=>{if(!mergedW.has(x.id))mergedW.set(x.id,x)});
 const mergedR=new Map<string,Routine>();remoteR.forEach(x=>mergedR.set(x.id,x));localR.forEach(x=>{if(!mergedR.has(x.id))mergedR.set(x.id,x)});
 const workouts=[...mergedW.values()].sort((a,b)=>(b.finishedAt||b.startedAt)-(a.finishedAt||a.startedAt));
 const routines=[...mergedR.values()];
 await Promise.all(localW.map(async w=>{
  const ref=doc(db,"users",uid,"workouts",w.id);const old=await getDoc(ref);const t=totals(w);const end=w.finishedAt||Date.now();
  await setDoc(ref,{userId:uid,title:w.title,notes:w.notes||"",startedAtMs:w.startedAt,finishedAtMs:w.finishedAt||0,durationSeconds:Math.max(0,Math.floor((end-w.startedAt)/1000)),totalVolumeKg:t.volume,totalSets:t.sets,totalReps:t.reps,prCount:0,visibility:"PRIVATE",payloadJson:JSON.stringify(w),createdAt:old.exists()?old.data().createdAt:serverTimestamp(),updatedAt:serverTimestamp()},{merge:true});
 }));
 await Promise.all(localR.map(async r=>{
  const ref=doc(db,"users",uid,"routines",r.id);const old=await getDoc(ref);
  await setDoc(ref,{userId:uid,name:r.name,folderName:"",notes:r.description||"",exerciseCount:r.exercises.length,scheduledDays:"",payloadJson:JSON.stringify(r),createdAt:old.exists()?old.data().createdAt:serverTimestamp(),updatedAt:serverTimestamp()},{merge:true});
 }));
 saveWorkouts(workouts);saveRoutines(routines);
 return {workouts:workouts.length,routines:routines.length};
}
