package ru.makasheva.bookdepository;

import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.FileProvider;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class BookFragment extends Fragment {

    private static final String ARG_BOOK_ID = "book_id";
    private static final String DIALOG_DATE = "DialogDate";
    private static final int REQUEST_DATE = 0;
    private static final int REQUEST_PHOTO = 1;
    private static final int REQUEST_CAMERA_PERMISSION = 2;

    private Book mBook;
    private File mPhotoFile;
    private EditText mTitleField;
    private CheckBox mReadedCheckBox;
    private TextView mDateTextView;
    private ImageButton mPhotoButton;
    private ImageView mPhotoView;
    private Button mOpenBrowserButton;

    public static BookFragment newInstance(UUID bookId) {
        Bundle args = new Bundle();
        args.putSerializable(ARG_BOOK_ID, bookId);
        BookFragment fragment = new BookFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);

        UUID bookId = (UUID) getArguments().getSerializable(ARG_BOOK_ID);
        if (bookId != null && getActivity() != null) {
            mBook = BookLab.get(getActivity()).getBook(bookId);
        }

        if (mBook != null && getActivity() != null) {
            mPhotoFile = BookLab.get(getActivity()).getPhotoFile(mBook);
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_book, container, false);

        if (mBook == null) {
            Toast.makeText(getActivity(), "Ошибка загрузки книги", Toast.LENGTH_SHORT).show();
            return v;
        }

        mTitleField = v.findViewById(R.id.book_title);
        mTitleField.setText(mBook.getTitle());
        mTitleField.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (mBook != null) {
                    mBook.setTitle(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        mDateTextView = v.findViewById(R.id.book_date);
        updateDate();
        mDateTextView.setOnClickListener(v1 -> {
            if (getFragmentManager() != null) {
                FragmentManager manager = getFragmentManager();
                DatePickerFragment dialog = DatePickerFragment.newInstance(mBook.getDate());
                dialog.setTargetFragment(BookFragment.this, REQUEST_DATE);
                dialog.show(manager, DIALOG_DATE);
            }
        });

        mReadedCheckBox = v.findViewById(R.id.book_readed);
        mReadedCheckBox.setChecked(mBook.isReaded());
        mReadedCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (mBook != null) {
                mBook.setReaded(isChecked);
            }
        });

        mPhotoButton = v.findViewById(R.id.book_camera);
        mPhotoView = v.findViewById(R.id.book_photo);

        mOpenBrowserButton = v.findViewById(R.id.book_open_browser);
        mOpenBrowserButton.setOnClickListener(v1 -> openBookInBrowser());

        // Обработчик нажатия на фото для открытия увеличенного изображения
        mPhotoView.setOnClickListener(v12 -> {
            if (mPhotoFile != null && mPhotoFile.exists()) {
                PhotoDialogFragment dialog = PhotoDialogFragment.newInstance(mPhotoFile.getPath());
                dialog.show(getChildFragmentManager(), "PhotoDialog");
            } else {
                Toast.makeText(getActivity(), "Фотография не добавлена", Toast.LENGTH_SHORT).show();
            }
        });

        setupCamera();
        updatePhotoView();

        return v;
    }

    private void openBookInBrowser() {
        String bookTitle = mBook.getTitle();
        if (bookTitle == null || bookTitle.trim().isEmpty()) {
            Toast.makeText(getActivity(), "Название книги не указано", Toast.LENGTH_SHORT).show();
            return;
        }

        String query = Uri.encode(bookTitle);
        Uri uri = Uri.parse("https://www.google.com/search?q=" + query);
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);

        if (intent.resolveActivity(getActivity().getPackageManager()) != null) {
            startActivity(intent);
        } else {
            Toast.makeText(getActivity(), "Браузер не найден", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupCamera() {
        if (mPhotoFile == null || getActivity() == null) {
            if (mPhotoButton != null) mPhotoButton.setEnabled(false);
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                getActivity().checkSelfPermission(android.Manifest.permission.CAMERA)
                        != PackageManager.PERMISSION_GRANTED) {
            requestCameraPermission();
        }

        Intent captureImage = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        PackageManager packageManager = getActivity().getPackageManager();
        boolean canTakePhoto = captureImage.resolveActivity(packageManager) != null;

        if (canTakePhoto) {
            Uri uri;
            if (Build.VERSION.SDK_INT < 24) {
                uri = Uri.fromFile(mPhotoFile);
            } else {
                uri = FileProvider.getUriForFile(requireActivity(),
                        requireActivity().getPackageName() + ".provider", mPhotoFile);
            }
            captureImage.putExtra(MediaStore.EXTRA_OUTPUT, uri);

            mPhotoButton.setOnClickListener(v -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M &&
                        getActivity() != null &&
                        getActivity().checkSelfPermission(android.Manifest.permission.CAMERA)
                                != PackageManager.PERMISSION_GRANTED) {
                    requestCameraPermission();
                    return;
                }
                startActivityForResult(captureImage, REQUEST_PHOTO);
            });
        } else {
            mPhotoButton.setEnabled(false);
            Toast.makeText(getActivity(), "Камера недоступна", Toast.LENGTH_SHORT).show();
        }
    }

    private void requestCameraPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            requestPermissions(new String[]{android.Manifest.permission.CAMERA},
                    REQUEST_CAMERA_PERMISSION);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode == REQUEST_CAMERA_PERMISSION) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                setupCamera();
                updatePhotoView();
            } else {
                Toast.makeText(getActivity(),
                        "Для добавления фото требуется разрешение на камеру",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updatePhotoView() {
        if (mPhotoView == null) return;

        if (mPhotoFile == null || !mPhotoFile.exists()) {
            mPhotoView.setImageDrawable(null);
            if (getActivity() != null) {
                mPhotoView.setBackgroundColor(getResources().getColor(android.R.color.darker_gray));
            }
        } else {
            try {
                if (getActivity() != null) {
                    android.graphics.Bitmap bitmap = PictureUtils.getScaledBitmap(mPhotoFile.getPath(), getActivity());
                    mPhotoView.setImageBitmap(bitmap);
                }
            } catch (Exception e) {
                e.printStackTrace();
                mPhotoView.setImageDrawable(null);
            }
        }
    }

    private void updateDate() {
        if (mDateTextView != null && mBook != null && mBook.getDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
            mDateTextView.setText(sdf.format(mBook.getDate()));
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode != Activity.RESULT_OK) {
            return;
        }
        if (requestCode == REQUEST_DATE) {
            if (data != null && data.hasExtra(DatePickerFragment.EXTRA_DATE)) {
                Date date = (Date) data.getSerializableExtra(DatePickerFragment.EXTRA_DATE);
                if (date != null) {
                    mBook.setDate(date);
                    updateDate();
                }
            }
        } else if (requestCode == REQUEST_PHOTO) {
            updatePhotoView();
        }
    }

    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        super.onCreateOptionsMenu(menu, inflater);
        inflater.inflate(R.menu.fragment_book, menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.menu_item_delete_book) {
            deleteBook();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void deleteBook() {
        if (mBook != null && getActivity() != null) {
            BookLab.get(getActivity()).deleteBook(mBook);
            Toast.makeText(getActivity(), "Книга удалена", Toast.LENGTH_SHORT).show();
            getActivity().finish();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        if (mBook != null && getActivity() != null) {
            BookLab.get(getActivity()).updateBook(mBook);
        }
    }
}