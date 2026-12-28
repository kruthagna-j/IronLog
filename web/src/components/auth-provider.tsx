"use client";
import { createContext,useContext,useEffect,useMemo,useState,type ReactNode } from "react";
import { createUserWithEmailAndPassword,onAuthStateChanged,signInWithEmailAndPassword,signOut,type User } from "firebase/auth";
import { getFirebaseClient } from "@/lib/firebase";
type FirebaseClient=NonNullable<ReturnType<typeof getFirebaseClient>>;
type AuthValue={user:User|null;configured:boolean;loading:boolean;signIn:(email:string,password:string)=>Promise<void>;signUp:(email:string,password:string)=>Promise<void>;logout:()=>Promise<void>};
const Context=createContext<AuthValue|null>(null);
export function AuthProvider({children}:{children:ReactNode}){
 const [client,setClient]=useState<FirebaseClient|null>(null);const [user,setUser]=useState<User|null>(null);const [loading,setLoading]=useState(true);
 useEffect(()=>{const current=getFirebaseClient();setClient(current);if(!current){setLoading(false);return}return onAuthStateChanged(current.auth,u=>{setUser(u);setLoading(false)})},[]);
 const value=useMemo<AuthValue>(()=>({user,configured:!!client,loading,signIn:async(email,password)=>{if(!client)throw new Error("Firebase web configuration is missing. Add the NEXT_PUBLIC_FIREBASE values to web/.env.local.");await signInWithEmailAndPassword(client.auth,email,password)},signUp:async(email,password)=>{if(!client)throw new Error("Firebase web configuration is missing. Add the NEXT_PUBLIC_FIREBASE values to web/.env.local.");await createUserWithEmailAndPassword(client.auth,email,password)},logout:async()=>{if(client)await signOut(client.auth)}}),[user,client,loading]);
 return <Context.Provider value={value}>{children}</Context.Provider>;
}
export function useAuth(){const value=useContext(Context);if(!value)throw new Error("useAuth must be used inside AuthProvider");return value}
