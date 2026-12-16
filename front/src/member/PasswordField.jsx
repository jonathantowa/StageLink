import {useState} from 'react'
import {Eye, EyeOff} from 'lucide-react'

export default function PasswordField({
    label,
    name,
    placeholder,
    autoComplete,
    required = true,
    minLength,
    maxLength,
                                          error,
}) {
    const [visible, setVisible] = useState(false)

    return (
        <div className="sl-password-field">
            <label htmlFor={name}>{label}</label>

            <div className="sl-password-input">
                <input
                    id={name}
                    name={name}
                    type={visible ? 'text' : 'password'}
                    placeholder={placeholder}
                    autoComplete={autoComplete}
                    required={required}
                    minLength={minLength}
                    maxLength={maxLength}
                    aria-invalid={!!error}
                    aria-describedby={error ? name + '-error' : undefined}
                />

                <button
                    type="button"
                    className="sl-password-toggle"
                    onClick={() => setVisible(!visible)}
                    aria-label={visible ? '비밀번호 숨기기' : '비밀번호 표시'}
                    aria-pressed={visible}
                >
                    {visible ? (
                        <EyeOff size={20} strokeWidth={1.7}/>
                    ) : (
                        <Eye size={20} strokeWidth={1.7}/>
                    )}
                </button>
            </div>
            {error && <small className="sl-field-error" id={name + '-error'} role="alert">{error}</small>}
        </div>
    )
}
