import '@testing-library/jest-dom/vitest'
import { fireEvent, render, screen } from '@testing-library/react'
import { describe, expect, it } from 'vitest'
import App from './App'

describe('BaselTrack simulator critical state', () => {
  it('starts in current implementation mode and resets synthetic state', () => {
    render(<App />)
    expect(screen.getByText('ACTUAL STATE')).toBeInTheDocument()
    expect(screen.getAllByText('EMP1001').length).toBeGreaterThan(0)
  })

  it('requires a source before creating a feed', async () => {
    render(<App />)
    fireEvent.click(screen.getAllByTitle('Ingestion Service')[0])
    expect(await screen.findByText('Dependency chain')).toBeInTheDocument()
    expect(screen.getAllByText(/Needs source/i).length).toBeGreaterThan(0)
  })

  it('keeps report workflow blocked in current mode', async () => {
    render(<App />)
    fireEvent.click(screen.getAllByTitle('Approval Workflow')[0])
    expect(await screen.findByText('Approved stage sequence')).toBeInTheDocument()
    expect(screen.getByText(/fail-closed/i)).toBeInTheDocument()
  })

  it('blocks remote provisioning in current mode because the proposal is local-only', async () => {
    render(<App />)
    fireEvent.click(screen.getAllByTitle('Database Initialization')[0])
    expect(await screen.findByText('Remote JDBC bootstrap')).toBeInTheDocument()
    expect(screen.getByText(/Pinned proposal is local-only/)).toBeInTheDocument()

    fireEvent.click(screen.getByRole('button', { name: 'Attempt remote apply' }))
    expect(await screen.findByText(/BLOCKED — the current proposal is local-only/)).toBeInTheDocument()
    expect(screen.getByText(/No target prompt or database write is allowed/)).toBeInTheDocument()
  })

  it('requires exact target confirmation and a reference in the fictional learning flow', async () => {
    render(<App />)
    fireEvent.click(screen.getAllByRole('button', { name: 'Learning mode' })[0])
    fireEvent.click(screen.getAllByTitle('Database Initialization')[0])
    expect(await screen.findByText('Remote JDBC bootstrap')).toBeInTheDocument()

    fireEvent.click(screen.getByRole('button', { name: 'Simulate approved apply' }))
    fireEvent.change(screen.getByLabelText('Exact target confirmation'), { target: { value: 'simulator-db.example:5432/baseltrack_dev' } })
    fireEvent.change(screen.getByLabelText('Fictional authorization reference'), { target: { value: 'SIM-APPROVAL-001' } })
    fireEvent.click(screen.getByRole('button', { name: 'Simulate approved apply' }))

    expect(await screen.findByText(/HYPOTHETICAL COMMIT/)).toBeInTheDocument()
  })
})
