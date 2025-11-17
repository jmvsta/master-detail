import React, { useState, useEffect } from 'react';
import { Modal, Button, Form } from 'react-bootstrap';
import { Document } from '../types';

interface DocumentModalProps {
  show: boolean;
  onHide: () => void;
  onSave: (document: Document) => void;
  document: Document | null;
}

const DocumentModal: React.FC<DocumentModalProps> = ({ show, onHide, onSave, document }) => {
  const [formData, setFormData] = useState<Document>({
    number: '',
    date: new Date().toISOString().split('T')[0],
    amount: 0,
    note: '',
    specifications: [],
  });

  useEffect(() => {
    if (document) {
      setFormData(document);
    } else {
      setFormData({
        number: '',
        date: new Date().toISOString().split('T')[0],
        amount: 0,
        note: '',
        specifications: [],
      });
    }
  }, [document, show]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSave(formData);
  };

  return (
    <Modal show={show} onHide={onHide} size="lg">
      <Modal.Header closeButton>
        <Modal.Title>{document ? 'Редактировать документ' : 'Создать документ'}</Modal.Title>
      </Modal.Header>
      <Form onSubmit={handleSubmit}>
        <Modal.Body>
          <Form.Group className="mb-3">
            <Form.Label>Номер документа *</Form.Label>
            <Form.Control
              type="text"
              value={formData.number}
              onChange={(e) => setFormData({ ...formData, number: e.target.value })}
              required
            />
          </Form.Group>

          <Form.Group className="mb-3">
            <Form.Label>Дата *</Form.Label>
            <Form.Control
              type="date"
              value={formData.date}
              onChange={(e) => setFormData({ ...formData, date: e.target.value })}
              required
            />
          </Form.Group>

          <Form.Group className="mb-3">
            <Form.Label>Примечание</Form.Label>
            <Form.Control
              as="textarea"
              rows={3}
              value={formData.note || ''}
              onChange={(e) => setFormData({ ...formData, note: e.target.value })}
            />
          </Form.Group>

          {document && (
            <Form.Group className="mb-3">
              <Form.Label>Сумма (автоматически пересчитывается)</Form.Label>
              <Form.Control
                type="text"
                value={formData.amount?.toFixed(2) || '0.00'}
                disabled
                readOnly
              />
            </Form.Group>
          )}

          {formData.specifications && formData.specifications.length > 0 && (
            <Form.Group className="mb-3">
              <Form.Label>Спецификации:</Form.Label>
              <ul>
                {formData.specifications.map((spec, index) => (
                  <li key={index}>
                    {spec.name} - {spec.amount?.toFixed(2)}
                  </li>
                ))}
              </ul>
            </Form.Group>
          )}
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={onHide}>
            Отмена
          </Button>
          <Button variant="primary" type="submit">
            Сохранить
          </Button>
        </Modal.Footer>
      </Form>
    </Modal>
  );
};

export default DocumentModal;

