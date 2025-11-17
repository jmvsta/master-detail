import React, { useState, useEffect } from 'react';
import { Modal, Button, Form } from 'react-bootstrap';
import { Specification } from '../types';

interface SpecificationModalProps {
  show: boolean;
  onHide: () => void;
  onSave: (specification: Specification) => void;
  specification: Specification | null;
}

const SpecificationModal: React.FC<SpecificationModalProps> = ({
  show,
  onHide,
  onSave,
  specification,
}) => {
  const [formData, setFormData] = useState<Specification>({
    name: '',
    amount: 0,
  });

  useEffect(() => {
    if (specification) {
      setFormData(specification);
    } else {
      setFormData({
        name: '',
        amount: 0,
      });
    }
  }, [specification, show]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    onSave(formData);
  };

  return (
    <Modal show={show} onHide={onHide}>
      <Modal.Header closeButton>
        <Modal.Title>
          {specification ? 'Редактировать спецификацию' : 'Добавить спецификацию'}
        </Modal.Title>
      </Modal.Header>
      <Form onSubmit={handleSubmit}>
        <Modal.Body>
          <Form.Group className="mb-3">
            <Form.Label>Наименование *</Form.Label>
            <Form.Control
              type="text"
              value={formData.name}
              onChange={(e) => setFormData({ ...formData, name: e.target.value })}
              required
            />
          </Form.Group>

          <Form.Group className="mb-3">
            <Form.Label>Сумма *</Form.Label>
            <Form.Control
              type="number"
              step="0.01"
              min="0"
              value={formData.amount}
              onChange={(e) =>
                setFormData({ ...formData, amount: parseFloat(e.target.value) || 0 })
              }
              required
            />
          </Form.Group>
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

export default SpecificationModal;

