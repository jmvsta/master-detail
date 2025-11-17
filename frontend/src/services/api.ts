import axios from 'axios';
import { Document, Specification } from '../types';

const API_BASE_URL = import.meta.env.VITE_API_URL || (window.location.hostname === 'localhost' ? 'http://localhost:9090/api' : '/api');

const api = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const documentService = {
  getAll: async (): Promise<Document[]> => {
    const response = await api.get<Document[]>('/documents');
    return response.data;
  },

  getById: async (id: number): Promise<Document> => {
    const response = await api.get<Document>(`/documents/${id}`);
    return response.data;
  },

  create: async (document: Document): Promise<Document> => {
    const response = await api.post<Document>('/documents', document);
    return response.data;
  },

  update: async (id: number, document: Document): Promise<Document> => {
    const response = await api.put<Document>(`/documents/${id}`, document);
    return response.data;
  },

  delete: async (id: number): Promise<void> => {
    await api.delete(`/documents/${id}`);
  },

  addSpecification: async (documentId: number, specification: Specification): Promise<Document> => {
    const response = await api.post<Document>(`/documents/${documentId}/specifications`, specification);
    return response.data;
  },

  removeSpecification: async (documentId: number, specificationId: number): Promise<Document> => {
    const response = await api.delete<Document>(`/documents/${documentId}/specifications/${specificationId}`);
    return response.data;
  },
};

