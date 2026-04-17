package ru.makasheva.bookdepository;

import android.app.Dialog;
import android.content.DialogInterface;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.DialogFragment;

import java.io.File;

public class PhotoDialogFragment extends DialogFragment {

    private static final String ARG_PHOTO_PATH = "photo_path";
    private ImageView mFullPhotoView;

    public static PhotoDialogFragment newInstance(String photoPath) {
        Bundle args = new Bundle();
        args.putString(ARG_PHOTO_PATH, photoPath);
        PhotoDialogFragment fragment = new PhotoDialogFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        String photoPath = getArguments().getString(ARG_PHOTO_PATH);

        View v = LayoutInflater.from(getActivity()).inflate(R.layout.dialog_photo, null);

        mFullPhotoView = v.findViewById(R.id.full_photo);

        if (photoPath != null) {
            File photoFile = new File(photoPath);
            if (photoFile.exists()) {
                // Масштабируем изображение под экран
                Bitmap bitmap = PictureUtils.getScaledBitmap(photoPath, getActivity());
                mFullPhotoView.setImageBitmap(bitmap);

                // Добавляем возможность закрыть диалог по нажатию на изображение
                mFullPhotoView.setOnClickListener(v1 -> dismiss());
            }
        }

        return new AlertDialog.Builder(getActivity())
                .setView(v)
                .setTitle("Обложка книги")
                .setPositiveButton("Закрыть", (dialog, which) -> dismiss())
                .create();
    }
}