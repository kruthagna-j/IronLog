export type SetKind="normal"|"warmup"|"drop"|"failure";
export type LoggedSet={id:string;weight:number;reps:number;completed:boolean;kind:SetKind;createdAt:number};
export type WorkoutExercise={id:string;exerciseId:string;name:string;sets:LoggedSet[];restSeconds:number};
export type WorkoutSession={id:string;title:string;startedAt:number;finishedAt?:number;exercises:WorkoutExercise[];notes:string};
export type Routine={id:string;name:string;description:string;exercises:{exerciseId:string;name:string;sets:number}[];updatedAt:number};
export type Exercise={id:string;name:string;muscle:string;primaryMuscles:string[];secondary:string[];equipment:string;category:string;difficulty:string;tracking:string;startPosition:string;instructions:string;breathingCue:string;commonMistakes:string;alternatives:string[];popular:boolean};
export const makeId=()=>typeof crypto!=="undefined"&&"randomUUID"in crypto?crypto.randomUUID():Math.random().toString(36).slice(2);
