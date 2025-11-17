import React from 'react';
import { Container } from 'react-bootstrap';
import DocumentList from './components/DocumentList';
import './App.css';

function App() {
  return (
    <Container fluid className="mt-4">
      <h1 className="mb-4">Master-Detail Application</h1>
      <DocumentList />
    </Container>
  );
}

export default App;

