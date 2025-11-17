import React, { useState, useEffect } from 'react';
import { Table, Button, Modal, Form, Alert, Row, Col } from 'react-bootstrap';
import { Document, Specification } from '../types';
import { documentService } from '../services/api';
import DocumentModal from './DocumentModal';
import SpecificationModal from './SpecificationModal';

const DocumentList: React.FC = () => {
  const [documents, setDocuments] = useState<Document[]>([]);
  const [selectedDocument, setSelectedDocument] = useState<Document | null>(null);
  const [showDocumentModal, setShowDocumentModal] = useState(false);
  const [showSpecificationModal, setShowSpecificationModal] = useState(false);
  const [editingDocument, setEditingDocument] = useState<Document | null>(null);
  const [editingSpecification, setEditingSpecification] = useState<Specification | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    loadDocuments();
  }, []);

  const loadDocuments = async () => {
    try {
      setLoading(true);
      const data = await documentService.getAll();
      setDocuments(data);
      setError(null);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Ошибка при загрузке документов');
    } finally {
      setLoading(false);
    }
  };

  const handleCreateDocument = () => {
    setEditingDocument(null);
    setShowDocumentModal(true);
  };

  const handleEditDocument = (document: Document) => {
    setEditingDocument(document);
    setShowDocumentModal(true);
  };

  const handleDeleteDocument = async (id: number) => {
    if (window.confirm('Вы уверены, что хотите удалить этот документ?')) {
      try {
        await documentService.delete(id);
        await loadDocuments();
        if (selectedDocument?.id === id) {
          setSelectedDocument(null);
        }
        setError(null);
      } catch (err: any) {
        setError(err.response?.data?.message || 'Ошибка при удалении документа');
      }
    }
  };

  const handleSaveDocument = async (document: Document) => {
    try {
      if (document.id) {
        await documentService.update(document.id, document);
      } else {
        await documentService.create(document);
      }
      await loadDocuments();
      setShowDocumentModal(false);
      setEditingDocument(null);
      setError(null);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Ошибка при сохранении документа');
    }
  };

  const handleAddSpecification = () => {
    if (!selectedDocument) {
      setError('Выберите документ для добавления спецификации');
      return;
    }
    setEditingSpecification(null);
    setShowSpecificationModal(true);
  };

  const handleSaveSpecification = async (specification: Specification) => {
    if (!selectedDocument) return;

    try {
      if (specification.id) {
        const updatedSpecs = selectedDocument.specifications.map(s =>
          s.id === specification.id ? specification : s
        );
        await documentService.update(selectedDocument.id!, {
          ...selectedDocument,
          specifications: updatedSpecs,
        });
      } else {
        await documentService.addSpecification(selectedDocument.id!, specification);
      }
      await loadDocuments();
      const updatedDoc = await documentService.getById(selectedDocument.id!);
      setSelectedDocument(updatedDoc);
      setShowSpecificationModal(false);
      setEditingSpecification(null);
      setError(null);
    } catch (err: any) {
      setError(err.response?.data?.message || 'Ошибка при сохранении спецификации');
    }
  };

  const handleDeleteSpecification = async (specificationId: number) => {
    if (!selectedDocument) return;

    if (window.confirm('Вы уверены, что хотите удалить эту спецификацию?')) {
      try {
        await documentService.removeSpecification(selectedDocument.id!, specificationId);
        await loadDocuments();
        const updatedDoc = await documentService.getById(selectedDocument.id!);
        setSelectedDocument(updatedDoc);
        setError(null);
      } catch (err: any) {
        setError(err.response?.data?.message || 'Ошибка при удалении спецификации');
      }
    }
  };

  const handleEditSpecification = (specification: Specification) => {
    setEditingSpecification(specification);
    setShowSpecificationModal(true);
  };

  return (
    <div>
      {error && (
        <Alert variant="danger" dismissible onClose={() => setError(null)}>
          {error}
        </Alert>
      )}

      <Row className="mb-3">
        <Col>
          <Button variant="primary" onClick={handleCreateDocument}>
            Добавить документ
          </Button>
        </Col>
      </Row>

      <Row>
        <Col md={6}>
          <h3>Документы (Master)</h3>
          {loading ? (
            <p>Загрузка...</p>
          ) : (
            <Table striped bordered hover>
              <thead>
                <tr>
                  <th>Номер</th>
                  <th>Дата</th>
                  <th>Сумма</th>
                  <th>Действия</th>
                </tr>
              </thead>
              <tbody>
                {documents.map((doc) => (
                  <tr
                    key={doc.id}
                    onClick={() => setSelectedDocument(doc)}
                    style={{
                      cursor: 'pointer',
                      backgroundColor: selectedDocument?.id === doc.id ? '#e7f3ff' : undefined,
                    }}
                  >
                    <td>{doc.number}</td>
                    <td>{doc.date}</td>
                    <td>{doc.amount?.toFixed(2)}</td>
                    <td onClick={(e) => e.stopPropagation()}>
                      <Button
                        variant="warning"
                        size="sm"
                        className="me-1"
                        onClick={() => handleEditDocument(doc)}
                      >
                        Редактировать
                      </Button>
                      <Button
                        variant="danger"
                        size="sm"
                        onClick={() => handleDeleteDocument(doc.id!)}
                      >
                        Удалить
                      </Button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </Table>
          )}
        </Col>

        <Col md={6}>
          <h3>Спецификации (Detail)</h3>
          {selectedDocument ? (
            <>
              <div className="mb-2">
                <strong>Документ:</strong> {selectedDocument.number} от {selectedDocument.date}
                <br />
                <strong>Сумма:</strong> {selectedDocument.amount?.toFixed(2)}
                {selectedDocument.note && (
                  <>
                    <br />
                    <strong>Примечание:</strong> {selectedDocument.note}
                  </>
                )}
              </div>
              <Button variant="success" size="sm" onClick={handleAddSpecification} className="mb-2">
                Добавить спецификацию
              </Button>
              <Table striped bordered hover size="sm">
                <thead>
                  <tr>
                    <th>Наименование</th>
                    <th>Сумма</th>
                    <th>Действия</th>
                  </tr>
                </thead>
                <tbody>
                  {selectedDocument.specifications && selectedDocument.specifications.length > 0 ? (
                    selectedDocument.specifications.map((spec) => (
                      <tr key={spec.id}>
                        <td>{spec.name}</td>
                        <td>{spec.amount?.toFixed(2)}</td>
                        <td>
                          <Button
                            variant="warning"
                            size="sm"
                            className="me-1"
                            onClick={() => handleEditSpecification(spec)}
                          >
                            Редактировать
                          </Button>
                          <Button
                            variant="danger"
                            size="sm"
                            onClick={() => handleDeleteSpecification(spec.id!)}
                          >
                            Удалить
                          </Button>
                        </td>
                      </tr>
                    ))
                  ) : (
                    <tr>
                      <td colSpan={3} className="text-center">
                        Нет спецификаций
                      </td>
                    </tr>
                  )}
                </tbody>
              </Table>
            </>
          ) : (
            <p className="text-muted">Выберите документ для просмотра спецификаций</p>
          )}
        </Col>
      </Row>

      <DocumentModal
        show={showDocumentModal}
        onHide={() => {
          setShowDocumentModal(false);
          setEditingDocument(null);
        }}
        onSave={handleSaveDocument}
        document={editingDocument}
      />

      {selectedDocument && (
        <SpecificationModal
          show={showSpecificationModal}
          onHide={() => {
            setShowSpecificationModal(false);
            setEditingSpecification(null);
          }}
          onSave={handleSaveSpecification}
          specification={editingSpecification}
        />
      )}
    </div>
  );
};

export default DocumentList;

