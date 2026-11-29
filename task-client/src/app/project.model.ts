//
// export interface Task  {
//   id:number;
//   title:string;
//   status:TaskStatus;
//   projectID:number;
//   assigneeID:number;
//   tagsID:number[];
//   dueDate:string;
// }

export interface Project {
  id:number;
  name:string;
  description:string;
  managerID:number
}
export interface CreateProjectRequest {
  name:string,
  description:string,
  // Sent by the client until the backend sets it itself (see checklist Part 2)
  createdAt:string,
  // Same spelling as managerID in the backend's CreateProjectRequest
  managerID:number
}
export interface UpdateProjectRequest {
  name:string,
  description:string
}
