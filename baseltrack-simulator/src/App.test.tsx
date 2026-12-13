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
})
