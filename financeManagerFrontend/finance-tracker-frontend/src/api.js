import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080/api",
  withCredentials: true
});

export const register = (user) => api.post("/users/register", user);

export const login = (email, password) =>
  api.post("/users/login", { email, password });

export const getTransactions = () => api.get("/transactions");

export const addTransaction = (transaction) =>
  api.post("/transactions", transaction);


export default api;
