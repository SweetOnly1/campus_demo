import axios from "axios";

const apiHost = window.location.hostname;
const apiPort = 8080;
const baseURL = `http://${apiHost}:${apiPort}/api`;

const client = axios.create({
  baseURL: baseURL,
  timeout: 10000
});

export const apiBaseURL = `http://${apiHost}:${apiPort}`;
export const wsBaseURL = `ws://${apiHost}:${apiPort}`;

export default client;
